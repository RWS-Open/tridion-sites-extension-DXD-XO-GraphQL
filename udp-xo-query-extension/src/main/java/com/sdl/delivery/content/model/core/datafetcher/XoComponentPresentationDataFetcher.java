package com.sdl.delivery.content.model.core.datafetcher;

import com.sdl.delivery.content.data.ComponentPresentationData;
import com.sdl.delivery.content.data.ItemData;
import com.sdl.delivery.content.dataloaders.ComponentPresentationDataLoader;
import graphql.schema.DataFetchingEnvironment;

import java.util.List;

/**
 * XO ComponentPresentation DataFetcher.
 */
public class XoComponentPresentationDataFetcher extends AbstractEntityDataFetcher
        <ComponentPresentationData, ComponentPresentationData> {

    private static final int PROMOTIONAL_COMPONENT_ID = 628;
    private static final int PROMOTIONAL_TEMPLATE_ID = 360;

    @Override
    public Class<ComponentPresentationData> getModelClass() {
        return ComponentPresentationData.class;
    }

    @Override
    protected ComponentPresentationData fetch(DataFetchingEnvironment environment, ExecutionArguments arguments) {
        ComponentPresentationDataLoader cpDataLoader = getDataLoaderProvider().getComponentPresentationDataLoader();

        ItemData page = environment.getSource();

        assert page != null;
        ComponentPresentationData componentPresentationData = null;
        List<ComponentPresentationData> componentPresentationsData = cpDataLoader.getComponentPresentations(
                page.getNamespaceId(),
                page.getPublicationId(),
                page.getItemId());

        if (componentPresentationsData == null || componentPresentationsData.isEmpty()) {
            return null;
        }

       int componentId = PROMOTIONAL_COMPONENT_ID; int templateID = PROMOTIONAL_TEMPLATE_ID;

        for (ComponentPresentationData cp : componentPresentationsData) {
            componentId = cp.getComponentId();
            templateID = cp.getTemplateId();
        }

        componentPresentationData =
                cpDataLoader.getComponentPresentation(
                        page.getNamespaceId(),
                        page.getPublicationId(),
                        componentId,
                        templateID
                );


        return componentPresentationData;
    }

    @Override
    protected ComponentPresentationData wrap(ComponentPresentationData data, ExecutionArguments arguments) {
        return data;
    }
    public String getName() {
        return "";
    }



    @Override
    protected boolean isConnection() {
        return false;
    }
}
