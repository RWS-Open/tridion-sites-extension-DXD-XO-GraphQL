package com.sdl.delivery.content.model.core.schema;

import com.sdl.delivery.content.model.core.datafetcher.XoContainerDataFetcher;
import com.sdl.delivery.content.model.core.resolver.GenericResolver;
import graphql.annotations.annotationTypes.GraphQLDataFetcher;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLPrettify;
import graphql.annotations.annotationTypes.GraphQLTypeResolver;

import java.util.List;

import static java.util.Collections.emptyList;

/**
 * Represents a xo container for items.
 */
@GraphQLTypeResolver(GenericResolver.class)
@GraphQLDescription("Represents a xo container for items.")
public interface XoContainer extends Relation {

    @GraphQLField
    @GraphQLPrettify
    @GraphQLDescription("Returns the items in this xo container.")
    @GraphQLDataFetcher(value = XoContainerDataFetcher.class)
    default List<Item> getContainerItems(
            @GraphQLName("types")
            @GraphQLDescription("the xo container types to include in the result set (optional)")
            List<ContainerType> containerTypes) {
        return emptyList();
    }
}
