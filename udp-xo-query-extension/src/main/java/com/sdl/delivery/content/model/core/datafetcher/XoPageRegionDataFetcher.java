package com.sdl.delivery.content.model.core.datafetcher;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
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
import org.springframework.context.annotation.Primary;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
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
public class XoPageRegionDataFetcher extends AbstractListDataFetcher<List<PageRegionData>, PageRegionData> {

    private final XoDiscoveryService discovery = new XoDiscoveryService();
    private final XoPageQueryBuilder queryBuilder = new XoPageQueryBuilder();
    private final XoQueryExecute xoQueryExecute = new XoQueryExecute();
    private final OkHttpClient client;
    private final ObjectMapper mapper;

    private final PageContentDataFetcher pageContentDataFetcher;
    private final String propertyName;

    public XoPageRegionDataFetcher(String propertyName) {
        this.client = new OkHttpClient.Builder().build();
        this.mapper =  new ObjectMapper();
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

        String path = environment.getExecutionStepInfo().getPath().toString();
        if (AbstractDataFetcher.getSource(environment) != null && AbstractDataFetcher.getSource(environment) instanceof
                PageRegionData) {
            path = "$." + propertyName;
        } else {
            path = "$." + propertyName;
           // path = "$." + path.substring(path.lastIndexOf(propertyName)).replaceAll("/", ".");
        }

        Set<String> filterMap;
        String filter = arguments.getArgument(ContentAPIConstants.FILTER_PARAM);
        if (filter != null) {
            filterMap = new HashSet<>(Arrays.asList(filter.trim().toLowerCase().split("\\s*,\\s*")));
        } else {
            filterMap = Collections.emptySet();
        }

        JsonPath jsonPath = JsonPath.compile(path);
        JSONArray data = (JSONArray) retrieveData(jsonPath, getContentData(environment));
        List<PageRegionData> regions = new ArrayList<>();
        if (data == null) {
            return regions;
        }
        for (Object datum : data) {
            Map map = (Map) datum;
            if (filterMap.isEmpty() || filterMap.contains(map.get("regionName").toString().toLowerCase())) {
                PageRegionData pageRegion = new PageRegionData();
                if (!arguments.getClaimValues().isEmpty()) {
                    JsonNode root;
                    String region = map.get("regionName").toString();
                    try {
                        Request request = xoQueryExecute.executeXoQuery(
                                queryBuilder.buildPayload(environment, region),
                                discovery.resolveXoDiscoveryUrl(environment),
                                client,
                                mapper
                        );

                        Response res = client.newCall(request).execute();
                        assert res.body() != null;
                        String promotionResponseString = res.body().string();

                        ObjectMapper objectMapper = new ObjectMapper();
                        root = objectMapper.readTree(promotionResponseString);


                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }

                    JsonNode attributes;
                   if (map.get("regionName") != null && !root.get("promotions").isEmpty()) {
                       attributes = root
                               .get("promotions").get(0)
                               .get("items").get(0)
                               .get("attributes");



                       Map<String, Object> promoComponent = new HashMap<>();
                       promoComponent.put("id", attributes.get("componentid").get("value").asText());
                       promoComponent.put("title", attributes.get("componentname").get("value").asText());

                       List<Map<String, Object>> components = (List<Map<String, Object>>) map.get("components");

                       if (components != null && !components.isEmpty()) {
                           Map<String, Object> component = components.get(0);
                           component.putAll(promoComponent);
                       } else {
                           components = new ArrayList<>();
                           components.add(promoComponent);
                           map.put("components", components);
                       }
                       pageRegion.setData(map);
                       regions.add(pageRegion);

                   } else {
                       pageRegion.setData(map);
                       regions.add(pageRegion);
                   }

                } else {
                    pageRegion.setData(map);
                    regions.add(pageRegion);
                }
            }
        }


        return regions;
    }

    private String getClaimRegion(ExecutionArguments arguments) {

        return null;
    }

    @Override
    protected List<PageRegionData> wrap(List<PageRegionData> data, ExecutionArguments arguments) {
        return data;
    }

    private Map getContentData(DataFetchingEnvironment environment) {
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
