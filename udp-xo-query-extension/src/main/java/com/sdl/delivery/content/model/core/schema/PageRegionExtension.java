package com.sdl.delivery.content.model.core.schema;

import com.sdl.delivery.content.model.core.datafetcher.XoPageRegionComponentDataFetcher;
import graphql.annotations.annotationTypes.GraphQLDataFetcher;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;

import java.util.List;

public class PageRegionExtension implements PageRegion {

    @GraphQLField
    @GraphQLName("xoComponentsTemplate")
    @GraphQLDescription("Returns the list of component templates in this region.")
    @GraphQLDataFetcher(value = XoPageRegionComponentDataFetcher.class)
    public List<ContentComponent> getXoComponentsTemplate(
            @GraphQLName("returnChildRegionComponentsTemplates")
            boolean returnChildRegionComponentsTemplates
    ) {
        return null;
    }
}
