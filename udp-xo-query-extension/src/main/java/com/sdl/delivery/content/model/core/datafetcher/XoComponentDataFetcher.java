package com.sdl.delivery.content.model.core.datafetcher;

import com.sdl.delivery.content.data.ComponentData;
import com.sdl.delivery.content.data.ComponentPresentationData;
import com.sdl.delivery.content.dataloaders.ComponentDataLoader;
import com.tridion.util.CMURI;
import graphql.schema.DataFetchingEnvironment;

import static com.sdl.delivery.content.model.core.utils.CMURIUtils.getSchemaUri;
import static com.sdl.delivery.content.utils.ContentAPIConstants.COMPONENT_ID;
import static com.sdl.delivery.content.utils.ContentAPIConstants.NAMESPACE_ID;
import static com.sdl.delivery.content.utils.ContentAPIConstants.PUBLICATION_ID;

/**
 * Xo Component DataFetcher.
 */
public class XoComponentDataFetcher extends AbstractEntityDataFetcher<ComponentData, ComponentData> {
    @Override
    public Class<ComponentData> getModelClass() {
        return ComponentData.class;
    }

    public String getName() {
        return "";
    }

    @Override
    protected ComponentData fetch(DataFetchingEnvironment environment, ExecutionArguments arguments) {

        boolean isBinaryComponentRequestOnly = isSingleInlineFragment(environment, "BinaryComponent");
        ComponentData component = null;

        if (AbstractDataFetcher.getSource(environment) == null) {
            Integer namespaceId = arguments.getArgument(NAMESPACE_ID);
            Integer publicationId = arguments.getArgument(PUBLICATION_ID);
            Integer componentId = arguments.getArgument(COMPONENT_ID);
            component = getComponent(isBinaryComponentRequestOnly, namespaceId, publicationId, componentId);
        } else {
            if (AbstractDataFetcher.getSource(environment) instanceof ComponentData) {
                component = AbstractDataFetcher.getSource(environment);
            }

            if (AbstractDataFetcher.getSource(environment) instanceof
                    ComponentPresentationData componentPresentationData) {
                //component = componentPresentationData.getComponent();
                Integer namespaceId = componentPresentationData.getNamespaceId();
                Integer publicationId = componentPresentationData.getPublicationId();
                Integer componentId = componentPresentationData.getComponentId();
                component = getComponent(isBinaryComponentRequestOnly, namespaceId, publicationId, componentId);
                if (component == null) {
                    // Load component data it is not loaded since before (when the component presentation was read)
                    component = getComponent(isBinaryComponentRequestOnly, componentPresentationData.getNamespaceId(),
                            componentPresentationData.getPublicationId(), componentPresentationData.getComponentId());
                }
            }

        }

        if (!isBinaryComponentRequestOnly && component != null && component.isMultimedia()) {
            CMURI schemaUri = getSchemaUri(component);
            if (getSchemaRegistrar(environment).isPotentiallyECL(schemaUri)) {
                return component;
            }

            ComponentData binaryComponent = getComponent(true, component.getNamespaceId(), component.getPublicationId(),
                    component.getItemId());

            if (binaryComponent != null) {
                return binaryComponent;
            }
        }
        return component;
    }

    @Override
    protected ComponentData wrap(ComponentData data, ExecutionArguments arguments) {
        return data;
    }

    @Override
    protected boolean isConnection() {
        return false;
    }

    private ComponentData getComponent(boolean isBinaryComponent, int namespaceId, int publicationId,
                                       int componentId) {
        ComponentDataLoader componentDataLoader = getDataLoaderProvider().getComponentDataLoader();
        return isBinaryComponent ?
                componentDataLoader.getBinaryComponentById(namespaceId, publicationId, componentId) :
                componentDataLoader.getComponentById(namespaceId, publicationId, componentId);
    }
}
