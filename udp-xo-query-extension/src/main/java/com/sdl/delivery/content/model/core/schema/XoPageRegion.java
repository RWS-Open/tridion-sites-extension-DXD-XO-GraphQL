package com.sdl.delivery.content.model.core.schema;

import com.sdl.delivery.content.model.core.datafetcher.XoPageRegionDataFetcher;
import com.sdl.delivery.content.model.core.resolver.XoPageRegionResolver;
import com.sdl.delivery.content.utils.ContentAPIConstants;
import graphql.annotations.annotationTypes.GraphQLDataFetcher;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLPrettify;
import graphql.annotations.annotationTypes.GraphQLTypeResolver;

import java.util.List;

import static com.sdl.delivery.content.utils.ContentAPIConstants.PAGE_REGIONS;
import static java.util.Collections.emptyList;

/**
 * Represents a xo page region.
 */
@GraphQLTypeResolver(XoPageRegionResolver.class)
@GraphQLDescription("Represents page & xo page region.")
public interface XoPageRegion extends PageRegion, Item, ContentFragment, XoContainer {
    @GraphQLField
    @GraphQLPrettify
    @GraphQLDescription("Returns the regions for the page & xo page")
    @GraphQLDataFetcher(value = XoPageRegionDataFetcher.class, args = PAGE_REGIONS)
    default List<PageRegion> getRegions(
            @GraphQLName(ContentAPIConstants.FILTER_PARAM)
            @GraphQLDescription("the page & xo page region filter (optional)")
            String filter) {
        return emptyList();
    }
}
