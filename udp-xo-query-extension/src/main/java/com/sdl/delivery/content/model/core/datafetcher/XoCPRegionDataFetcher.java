package com.sdl.delivery.content.model.core.datafetcher;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.sdl.delivery.content.data.ComponentPresentationData;
import com.sdl.delivery.content.data.ContentData;
import com.sdl.delivery.content.data.PageRegionData;
import com.sdl.delivery.content.model.core.utils.XoDiscoveryService;
import com.sdl.delivery.content.model.core.utils.XoPageQueryBuilder;
import com.sdl.delivery.content.model.core.utils.XoQueryExecute;
import com.sdl.delivery.content.utils.ContentAPIConstants;
import graphql.schema.DataFetchingEnvironment;
import net.minidev.json.JSONArray;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.sdl.delivery.content.dataloaders.broker.mapper.DataModelsMapper.mapJsonData;
import static com.sdl.delivery.content.model.core.utils.JsonUtils.OBJECT_MAPPER;

/**
 * Handle fetching data describing xo page regions.
 */
@Primary
public class XoCPRegionDataFetcher extends AbstractListDataFetcher<List<PageRegionData>, PageRegionData> {
    private static final Logger LOG = LoggerFactory.getLogger(XoCPRegionDataFetcher.class);

    private final XoDiscoveryService discovery = new XoDiscoveryService();
    private final XoPageQueryBuilder queryBuilder = new XoPageQueryBuilder();
    private final XoQueryExecute xoQueryExecute = new XoQueryExecute();

    private final OkHttpClient client;
    private final ObjectMapper mapper;

    private final PageContentDataFetcher pageContentDataFetcher;
    private final String propertyName;

    public XoCPRegionDataFetcher(String propertyName) {
        this.client = new OkHttpClient.Builder().build();
        this.mapper = new ObjectMapper();
        this.propertyName = propertyName;
        this.pageContentDataFetcher = new PageContentDataFetcher();
    }

    public String getName() {
        return "";
    }

    @Override
    public Class<PageRegionData> getModelClass() {
        return PageRegionData.class;
    }

    @Override
    protected List<PageRegionData> fetch(DataFetchingEnvironment environment, ExecutionArguments arguments) {
        LOG.debug("Fetching XO Component Presentation Regions for propertyName={}", propertyName);
        String path = environment.getExecutionStepInfo().getPath().toString();
        if (AbstractDataFetcher.getSource(environment) != null && AbstractDataFetcher.getSource(environment) instanceof
                PageRegionData) {
            path = "$." + propertyName;
        } else {
            path = "$." + propertyName;
        }

        Set<String> filterMap;
        String filter = arguments.getArgument(ContentAPIConstants.FILTER_PARAM);
        if (filter != null) {
            filterMap = new HashSet<>(Arrays.asList(filter.trim().toLowerCase().split("\\s*,\\s*")));
        } else {
            filterMap = Collections.emptySet();
        }

        JsonPath jsonPath = JsonPath.compile(path);
        LOG.debug("Compiled JsonPath expression={}", path);

        JSONArray data = (JSONArray) retrieveData(jsonPath, getContentData(environment));

        List<PageRegionData> regions = null;
        for (Object datum : data) {
            Map map = (Map) datum;
            regions = null;
            if (AbstractDataFetcher.getSource(environment) != null) {
                if (data == null) {
                    return regions;
                }
                JsonNode root;
                String region = map.get("regionName").toString();
                try {
                    Request request = xoQueryExecute.executeXoQuery(
                            queryBuilder.buildPayload(environment, region),
                            discovery.resolveXoDiscoveryUrl(environment),
                            client,
                            mapper
                    );

                    if (request == null) {
                        LOG.error("XO Query URL is NULL. Capabilities not loaded.");
                    }

                    LOG.info("Calling XO Query Service...");
                    LOG.debug("XO Request URL = {}", request.url());
                    Response res = client.newCall(request).execute();
                    LOG.info("XO HTTP status = {}", res.code());
                    assert res.body() != null;
                    String promotionResponseString = res.body().string();
                    LOG.debug("XO Promotion raw response = {}", promotionResponseString);

                    ObjectMapper objectMapper = new ObjectMapper();
                    root = objectMapper.readTree(promotionResponseString);

                } catch (Exception e) {
                    LOG.error("Error executing XO query", e);
                    throw new RuntimeException(e);
                }
                Integer componentID = (
                        (ComponentPresentationData) AbstractDataFetcher.
                                getSource(environment)).getComponentId();
                List<Map<String, Object>> components = (List<Map<String, Object>>) map.get("components");
                for (Map<String, Object> component : components) {
                    Integer promotionCID = Integer.parseInt(component.get("id").toString().split("-")[1]);
                    JsonNode promotionRegions;
                    if (componentID.equals(promotionCID)) {
                        regions = new ArrayList<>();
                        if (filterMap.isEmpty() || filterMap.contains(map.get("regionName").toString().toLowerCase())) {
                            PageRegionData pageRegion = new PageRegionData();
                            pageRegion.setData(map);
                            regions.add(pageRegion);
                            return regions;
                        }
                    } else if (map.get("regionName") != null && !root.get("promotions").isEmpty()) {
                        promotionRegions = root
                                .get("promotions").get(0)
                                .get("regions");

                        if (map.get("regionName").equals(promotionRegions)) {
                            regions = new ArrayList<>();
                            if (filterMap.isEmpty() || filterMap.contains(
                                    map.get("regionName").toString().toLowerCase())) {
                                PageRegionData pageRegion = new PageRegionData();
                                pageRegion.setData(map);
                                regions.add(pageRegion);
                                return regions;
                            }
                        }
                    }
                }
            }
        }

        return regions;
    }

    @Override
    protected List<PageRegionData> wrap(List<PageRegionData> data, ExecutionArguments arguments) {
        return data;
    }

    private Map getContentData(DataFetchingEnvironment environment) {
        LOG.debug("getContentData(): source object");

        if (AbstractDataFetcher.getSource(environment) != null && AbstractDataFetcher.getSource(environment) instanceof
                PageRegionData pageRegion) {
            return pageRegion.getData();
        }

        ContentData contentData = pageContentDataFetcher.get(environment);
        if (contentData.getData() == null) {
            contentData.setData(mapJsonData(contentData.getRawContentData()));
        }

        return contentData.getData();
    }

    private Object retrieveData(JsonPath jsonPath, Map source) {
        try {
            return jsonPath.read(OBJECT_MAPPER.writeValueAsString(source));
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    protected boolean isConnection() {
        return false;
    }
}
