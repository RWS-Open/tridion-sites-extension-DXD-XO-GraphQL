package com.sdl.delivery.content.model.core.datafetcher;

import com.sdl.delivery.content.data.ComponentPresentationData;
import com.sdl.delivery.content.data.ItemData;
import com.sdl.delivery.content.dataloaders.ComponentPresentationDataLoader;
import graphql.schema.DataFetchingEnvironment;

import java.util.List;

/**
 * XO ComponentPresentations DataFetcher.
 */
public class XoComponentPresentationsDataFetcher extends AbstractListDataFetcher
        <List<ComponentPresentationData>, ComponentPresentationData> {
    public String getName() {
        return "";
    }

    @Override
    public Class<ComponentPresentationData> getModelClass() {
        return ComponentPresentationData.class;
    }

    @Override
    protected List<ComponentPresentationData> fetch(DataFetchingEnvironment environment, ExecutionArguments arguments) {
        ComponentPresentationDataLoader cpDataLoaders = getDataLoaderProvider().getComponentPresentationDataLoader();

        ItemData page = environment.getSource();

        assert page != null;
        return cpDataLoaders.getComponentPresentations(
                page.getNamespaceId(),
                page.getPublicationId(),
                page.getItemId()
        );
    }

    @Override
    protected List<ComponentPresentationData> wrap(List<ComponentPresentationData> data, ExecutionArguments arguments) {
        return data;
    }

    @Override
    protected boolean isConnection() {
        return false;
    }
}
