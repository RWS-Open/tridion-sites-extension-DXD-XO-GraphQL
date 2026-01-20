package com.sdl.delivery.content.model.core.datafetcher;

import com.sdl.delivery.content.data.ComponentData;
import com.sdl.delivery.content.data.ComponentPresentationData;
import com.sdl.delivery.content.data.PageRegionData;
import com.sdl.delivery.content.data.TemplateData;
import com.sdl.delivery.content.dataloaders.ComponentDataLoader;
import com.sdl.delivery.content.dataloaders.TemplateDataLoader;
import com.tridion.util.CMURI;
import graphql.schema.DataFetchingEnvironment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.sdl.delivery.content.utils.ContentAPIConstants.RETURN_CHILD_REGION_COMPONENTS;
import static com.tridion.TCDItemTypes.COMPONENT_TEMPLATE;

public class XoPageRegionComponentPresentationDataFetcher extends AbstractListDataFetcher<
        List<ComponentPresentationData>,
        ComponentPresentationData> {

    private final PageContentDataFetcher pageContentDataFetcher = new PageContentDataFetcher();
    public String getName() {
        return "";
    }

    @Override
    public Class<ComponentPresentationData> getModelClass() {
        return ComponentPresentationData.class;
    }

    @Override
    protected boolean isConnection() {
        return false;
    }

    @Override
    protected List<ComponentPresentationData> fetch(
            DataFetchingEnvironment env,
            ExecutionArguments args) {

        if (getSource(env) == null) {
            return null;
        }

        boolean includeChildren =
                args.getArgument(RETURN_CHILD_REGION_COMPONENTS, false);

        List<Map<String, Object>> componentLinks = new ArrayList<>();

        if (getSource(env) instanceof PageRegionData region) {
            fetchAllChildRegionComponentsTemplate(
                    componentLinks,
                    region.getData(),
                    includeChildren
            );
        }

        if (componentLinks.isEmpty()) {
            return null;
        }

        ComponentDataLoader componentLoader =
                getDataLoaderProvider().getComponentDataLoader();

        TemplateDataLoader templateLoader =
                getDataLoaderProvider().getTemplateDataLoader();

        List<ComponentPresentationData> result = new ArrayList<>();

        for (Map<String, Object> link : componentLinks) {

            CMURI templateUri = null;
            ComponentData component = null;
            try {
                CMURI componentUri = new CMURI((String) link.get("id"));
                component = componentLoader.getComponentByUri(componentUri);

                // 🔑 Template comes from schema
                Map schema = (Map) link.get("schema");
                if (schema == null) {
                    continue;
                }

                templateUri = new CMURI((String) schema.get("id"));

            } catch (Exception e) {
                e.printStackTrace();
            }


            TemplateData template =
                    templateLoader.getTemplateById(
                            1,
                            templateUri.getPublicationId(),
                            templateUri.getItemId(),
                            COMPONENT_TEMPLATE
                    );

            ComponentPresentationData cp =
                    new ComponentPresentationData();
            cp.setComponent(component);
            cp.setTemplate(template);

            result.add(cp);
        }

        return result;
    }

    private void fetchAllChildRegionComponentsTemplate(
            List<Map<String, Object>> allComponents,
            Map content,
            boolean getChildren) {
        if (content == null || content.isEmpty()) {
            return;
        }
        Object object = content.get("schema");
        if (object != null) {
            allComponents.add((Map<String, Object>) object);
        }
        if (!getChildren) {
            return;
        }
        object = content.get("regions");
        if (object == null) {
            return;
        }
        for (Object region : (List) object) {
            fetchAllChildRegionComponentsTemplate(allComponents, (Map) region, true);
        }
    }

    @Override
    protected List<ComponentPresentationData> wrap(List<ComponentPresentationData> data, ExecutionArguments arguments) {
        return data;
    }
}

