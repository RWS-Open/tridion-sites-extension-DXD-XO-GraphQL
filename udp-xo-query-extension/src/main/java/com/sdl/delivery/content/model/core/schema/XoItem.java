package com.sdl.delivery.content.model.core.schema;

import com.sdl.delivery.content.model.core.datafetcher.XoComponentDataFetcher;
import com.sdl.delivery.content.model.core.resolver.ItemsResolver;
import graphql.annotations.annotationTypes.GraphQLDataFetcher;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLPrettify;
import graphql.annotations.annotationTypes.GraphQLTypeResolver;

/**
 * Represents an item. The root of all content models.
 */
@GraphQLTypeResolver(ItemsResolver.class)
@GraphQLDescription("Represents an XO item. The root of all content models.")
public interface XoItem extends Item, Node {

    @GraphQLField
    @GraphQLName("xoComponent")
    @GraphQLPrettify
    @GraphQLDescription("Returns the component of the component presentation.")
    @GraphQLDataFetcher(XoComponentDataFetcher.class)
    default ContentComponent getXoComponent() {
        return null;
    }
}
