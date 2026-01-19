package com.sdl.delivery.content.model.core.datafetcher;

import com.sdl.delivery.content.data.ComponentData;
import graphql.schema.DataFetchingEnvironment;

import java.util.List;

/**
 * Xo Component DataFetcher.
 */
public class XoComponentsDataFetcher extends AbstractListDataFetcher<List<ComponentData>, ComponentData> {

    @Override
    protected List<ComponentData> fetch(DataFetchingEnvironment environment, ExecutionArguments arguments) {
        return List.of();
    }

    @Override
    protected List<ComponentData> wrap(List<ComponentData> data, ExecutionArguments arguments) {
        return List.of();
    }
    public String getName() {
        return "";
    }

    @Override
    public Class<ComponentData> getModelClass() {
        return null;
    }

    @Override
    protected boolean isConnection() {
        return false;
    }
}
