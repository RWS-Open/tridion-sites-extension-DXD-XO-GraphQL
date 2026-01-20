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
import okhttp3.MediaType;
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
public class XoPageRegionCPDataFetcher extends AbstractListDataFetcher<List<PageRegionData>, PageRegionData> {

    private final XoDiscoveryService discovery = new XoDiscoveryService();
    private final XoPageQueryBuilder queryBuilder = new XoPageQueryBuilder();
    private final XoQueryExecute xoQueryExecute = new XoQueryExecute();
    private OkHttpClient client;
    private final ObjectMapper mapper;

    private final PageContentDataFetcher pageContentDataFetcher;

    public XoPageRegionCPDataFetcher() {
        this.client = new OkHttpClient.Builder().build();
        this.mapper =  new ObjectMapper();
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
        String propertyName = "regions";
        String path = "$." + propertyName;

        Set<String> filterMap;
        String filter = arguments.getArgument(ContentAPIConstants.FILTER_PARAM);
        if (filter != null) {
            filterMap = new HashSet<>(Arrays.asList(filter.trim().toLowerCase().split("\\s*,\\s*")));
        } else {
            filterMap = Collections.emptySet();
        }

        JsonPath jsonPath = JsonPath.compile(path);
        JSONArray data = (JSONArray) retrieveData(jsonPath, getContentData(environment));

        String pageID = "tcm_7-274-64";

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

                       String componentId = attributes.get("componentid") != null ?
                               attributes.get("componentid").get("value").asText() : null;

                       String componentTemplateId = null;
                       if (componentId != null) {
                           componentTemplateId = getComponentTemplateIdForComponent(pageID, componentId);
                       }

                       Map<String, Object> promoComponent = new HashMap<>();
                       promoComponent.put("id", componentId);
                       promoComponent.put("title", attributes.get("componentname").get("value").asText());

                       promoComponent.put("templateId", componentTemplateId);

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

    private String getComponentTemplateIdForComponent(String pageID, String componentID) {
        client = new OkHttpClient().newBuilder().build();

        MediaType mediaType = MediaType.parse("text/plain");
        /*RequestBody body = RequestBody.create(mediaType, "");*/

        Request request = new Request.Builder()
                .url("https://sites.tridiondemo.com/api/v3.0/items/" + pageID) // Dynamically pass the pageID
                .method("GET", null) // Use GET method
                .build();

        try {
            Response response = client.newCall(request).execute();

            if (response.isSuccessful() && response.body() != null) {
                String jsonResponse = response.body().string();
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode responseJson = objectMapper.readTree(jsonResponse);

                JsonNode regions = responseJson.get("regions");
                if (regions != null && regions.isArray()) {
                    for (JsonNode regionNode : regions) {
                        String regionName = regionNode.get("RegionName").asText();
                        JsonNode componentPresentations = regionNode.get("ComponentPresentations");
                        if (componentPresentations != null && componentPresentations.isArray()) {
                            for (JsonNode componentPresentation : componentPresentations) {
                                JsonNode component = componentPresentation.get("Component");
                                JsonNode componentTemplate = componentPresentation.get("ComponentTemplate");
                                if (componentTemplate != null && component != null) {
                                    String componentId = component.get("IdRef").asText();
                                    String componentTemplateId = componentTemplate.get("IdRef").asText();
                                    String componentTemplateTitle = componentTemplate.get("Title").asText();

                                    return componentTemplateId;
                                }
                            }
                        }
                    }
                }
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    @Override
    protected boolean isConnection() {
        return false;
    }
}
