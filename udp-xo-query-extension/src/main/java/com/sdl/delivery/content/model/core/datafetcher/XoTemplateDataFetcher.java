package com.sdl.delivery.content.model.core.datafetcher;

import com.sdl.delivery.content.data.ComponentPresentationData;
import com.sdl.delivery.content.data.ItemData;
import com.sdl.delivery.content.data.PageData;
import com.sdl.delivery.content.data.TemplateData;
import com.sdl.delivery.content.dataloaders.TemplateDataLoader;
import graphql.schema.DataFetchingEnvironment;

import static com.tridion.ItemTypes.COMPONENT_TEMPLATE;
import static com.tridion.ItemTypes.PAGE_TEMPLATE;

/**
 * Xo Template DataFetcher.
 */
public class XoTemplateDataFetcher extends AbstractEntityDataFetcher<TemplateData, TemplateData> {
    public String getName() {
        return "";
    }

    @Override
    public Class<TemplateData> getModelClass() {
        return TemplateData.class;
    }

    @Override
    protected TemplateData fetch(DataFetchingEnvironment environment, ExecutionArguments arguments) {
        ItemData itemData = AbstractDataFetcher.getSource(environment);
        TemplateDataLoader templateDataLoader = getDataLoaderProvider().getTemplateDataLoader();
        if (itemData instanceof PageData) {
            return templateDataLoader.getTemplateById(itemData.getNamespaceId(), itemData.getPublicationId(),
                    ((PageData) itemData).getTemplateId(), PAGE_TEMPLATE);
        }
        if (itemData instanceof ComponentPresentationData) {
            ComponentPresentationData componentPresentation = (ComponentPresentationData) itemData;
            //TemplateData template = componentPresentation.getTemplate();
            TemplateData template = null;
            if (template != null && template.getTitle() != null) {
                // Use template already loaded on the component presentation
                //
                return componentPresentation.getTemplate();
            }
            // Try to load template if it's available
            //
            template = templateDataLoader.getTemplateById(itemData.getNamespaceId(),
                    itemData.getPublicationId(),
                    ((ComponentPresentationData) itemData).getTemplateId(),
                    COMPONENT_TEMPLATE);
            if (template != null) {
                return template;
            }
            // Use existing template as it might be partly loaded before
            //
            return componentPresentation.getTemplate();
        }
        return null;
    }

    @Override
    protected TemplateData wrap(TemplateData data, ExecutionArguments arguments) {
        return data;
    }

    @Override
    protected boolean isConnection() {
        return false;
    }
}
