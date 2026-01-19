package com.sdl.delivery.content.model.core.datafetcher;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sdl.delivery.content.data.ComponentPresentationData;
import com.sdl.delivery.content.data.ContentData;
import com.sdl.delivery.content.data.ItemData;
import com.sdl.delivery.content.data.PageData;
import com.sdl.delivery.content.data.PageRegionData;
import com.sdl.delivery.content.data.parameters.ClaimValue;
import com.sdl.delivery.content.dataloaders.ComponentPresentationDataLoader;
import com.sdl.delivery.content.model.core.schema.ContainerType;
import com.sdl.delivery.content.model.core.utils.XoDiscoveryService;
import com.sdl.delivery.content.model.core.utils.XoPageQueryBuilder;
import com.sdl.delivery.content.model.core.utils.XoQueryExecute;
import graphql.schema.DataFetchingEnvironment;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.sdl.delivery.content.data.parameters.ClaimValueType.STRING;
import static com.sdl.delivery.content.dataloaders.broker.mapper.DataModelsMapper.mapJsonData;
import static com.sdl.delivery.content.utils.ContentAPIConstants.TYPES_PARAM;

/**
 * Xo Container DataFetcher.
 */
public class XoContainerDataFetcher extends AbstractListDataFetcher<List<ItemData>, ItemData> {

    private final XoDiscoveryService discovery = new XoDiscoveryService();
    private final XoPageQueryBuilder queryBuilder = new XoPageQueryBuilder();
    private final XoQueryExecute xoQueryExecute = new XoQueryExecute();
    private final OkHttpClient client;
    private final ObjectMapper mapper;

    private final PageContentDataFetcher pageContentDataFetcher;

    public XoContainerDataFetcher() {
        this.client = new OkHttpClient.Builder().build();
        this.mapper = new ObjectMapper();
        this.pageContentDataFetcher = new PageContentDataFetcher();
    }

    public String getName() {
        return "";
    }

    @Override
    public Class<ItemData> getModelClass() {
        return ItemData.class;
    }

    @Override
    protected List<ItemData> fetch(DataFetchingEnvironment environment, ExecutionArguments arguments) {
        List<ContainerType> containerTypes = arguments.getArgument(TYPES_PARAM);
        List<ItemData> containerItems = new ArrayList<>();

        if (AbstractDataFetcher.getSource(environment) instanceof PageData pageData) {
            if (containerTypes == null) {
                if (getContentData(environment) instanceof Map mapData) {
                //addToResultList(getXoComponentPresentations(pageData), containerItems);
                addToResultList(getComponentPresentations(pageData, environment, mapData), containerItems);
                }
            }
        }
        return containerItems;
    }

    @Override
    protected List<ItemData> wrap(List<ItemData> data, ExecutionArguments arguments) {
        return data;
    }

    private List<ComponentPresentationData> getComponentPresentations(
            PageData pageData, DataFetchingEnvironment environment, Map mapData) {
        ComponentPresentationDataLoader loader = getDataLoaderProvider().getComponentPresentationDataLoader();

        List<ComponentPresentationData> componentPresentationDataList = loader.getComponentPresentations(
                pageData.getNamespaceId(), pageData.getPublicationId(),
                pageData.getItemId());

        Map<String, Object> content = getContentData(environment);
        Object regionsObj = content.get("regions");

        for (ComponentPresentationData componentPresentationData : componentPresentationDataList) {
            String cpComponentId = String.valueOf(componentPresentationData.getComponentId());
            boolean matched = false;

            String regionName = null;
            if (regionsObj instanceof List<?>) {
                List<Map<String, Object>> regions =
                        (List<Map<String, Object>>) regionsObj;
                for (Map<String, Object> region : regions) {
                    Object componentsObj = region.get("components");
                    regionName = region.get("regionName").toString();

                    if (componentsObj instanceof List<?> components && !components.isEmpty()) {
                        Object first = components.get(0);
                        if (first instanceof Map<?, ?> componentMap) {
                            String cmUri = componentMap.get("id").toString().split("-")[1];

                            if (cpComponentId.equals(cmUri)) {
                                JsonNode root = getXoComponent(environment, regionName);

                                JsonNode attributes;
                                if (region.get("regionName") != null && !root.get("promotions").isEmpty()) {
                                    attributes = root
                                            .get("promotions").get(0)
                                            .get("items").get(0)
                                            .get("attributes");

                                    if (attributes.isMissingNode()) {
                                        continue;
                                    }
                                    String tcmUri = attributes.get("componentid").get("value").asText();
                                    String templateUri = attributes.get("templateid").get("value").asText();
                                    int itemId = Integer.parseInt(tcmUri.split("-")[1]);
                                    int templateItemId = Integer.parseInt(templateUri.split("-")[1]);

                                    componentPresentationData.setComponentId(itemId);
                                    componentPresentationData.setTemplateId(templateItemId);


                                }
                            }
                        }
                    }
                }
            }
            componentPresentationData.setItemId((
                    (PageData) environment.getSource()).getItemId());
            componentPresentationData.setTitle(((
                    PageData) environment.getSource()).getTitle());

        }

        ComponentPresentationData componentPresentationData = new ComponentPresentationData();

        Object regionsData = mapData.get("regions");

        if (regionsObj instanceof List<?>) {

            List<Map<String, Object>> regions = (List<Map<String, Object>>) regionsObj;

            for (Map<String, Object> region : regions) {

                String regionName = (String) region.get("regionName");

                List<ClaimValue> claims = new ArrayList<>();

                claims.add(new ClaimValue("regionName", regionName, STRING));

                claims.add(new ClaimValue("regionData", region.toString(), STRING));

                componentPresentationData.setContextData(claims);
            }
        }


        return componentPresentationDataList;
    }

    private void addToResultList(List<? extends ItemData> itemData, List<ItemData> resultList) {
        if (itemData != null) {
            resultList.addAll(itemData);
        }
    }

    private JsonNode getXoComponent(DataFetchingEnvironment environment, String regionName) {
        try {
            Request request = xoQueryExecute.executeXoQuery(
                    queryBuilder.buildPayload(environment, regionName),
                    discovery.resolveXoDiscoveryUrl(environment),
                    client,
                    mapper
            );

            Response res = client.newCall(request).execute();
            assert res.body() != null;
            String promotionResponseString = res.body().string();

            ObjectMapper objectMapper = new ObjectMapper();

            return objectMapper.readTree(promotionResponseString);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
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

    @Override
    protected boolean isConnection() {
        return false;
    }
}
