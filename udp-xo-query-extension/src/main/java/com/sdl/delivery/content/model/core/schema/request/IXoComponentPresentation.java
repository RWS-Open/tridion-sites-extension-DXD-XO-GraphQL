package com.sdl.delivery.content.model.core.schema.request;

import com.sdl.delivery.content.model.core.datafetcher.XoPageRegionComponentDataFetcher;
import com.sdl.delivery.content.model.core.schema.ContentComponent;
import com.sdl.delivery.content.model.core.schema.Item;
import com.sdl.delivery.content.utils.ContentAPIConstants;
import graphql.annotations.annotationTypes.GraphQLDataFetcher;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLPrettify;

import java.util.Collections;
import java.util.List;

@GraphQLDescription("Represents a xo page region.")
public interface IXoComponentPresentation extends Item {

    @GraphQLField
    @GraphQLPrettify
    @GraphQLDescription("Returns the list of components template in region.")
    @GraphQLDataFetcher(value = XoPageRegionComponentDataFetcher.class)
    default List<ContentComponent> getXoComponentsTemplate(
            @GraphQLName(ContentAPIConstants.RETURN_CHILD_REGION_COMPONENTS)
            @GraphQLDescription("return all child region components (optional)")
            boolean returnChildRegionComponentsTemplates
    ) {
        return Collections.emptyList();
    }
}
