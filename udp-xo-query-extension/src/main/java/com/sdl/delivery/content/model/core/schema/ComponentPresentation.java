package com.sdl.delivery.content.model.core.schema;

import com.sdl.delivery.content.model.core.datafetcher.ComponentPresentationRawContentDataFetcher;
import com.sdl.delivery.content.model.core.datafetcher.ContentDataFetcher;
import com.sdl.delivery.content.model.core.datafetcher.XoCPRegionDataFetcher;
import com.sdl.delivery.content.model.core.datafetcher.XoComponentDataFetcher;
import com.sdl.delivery.content.model.core.datafetcher.XoTemplateDataFetcher;
import com.sdl.delivery.content.utils.ContentAPIConstants;
import graphql.annotations.annotationTypes.GraphQLDataFetcher;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLPrettify;
import graphql.annotations.annotationTypes.GraphQLType;

import java.util.List;

import static com.sdl.delivery.content.utils.ContentAPIConstants.PAGE_REGIONS;
import static java.util.Collections.emptyList;

/**
 * Represents a component presentation which has a component & xo component associated with a template.
 */
@GraphQLType
@GraphQLDescription("Represents a component presentation " +
        "which has a component & xo component associated with a template.")
public class ComponentPresentation implements ContentFragment, Item, XoPageRegion, PageRegion {

    @GraphQLField
    @GraphQLPrettify
    @GraphQLDescription("Returns the component template of the component presentation.")
    @GraphQLDataFetcher(XoTemplateDataFetcher.class)
    public Template getComponentTemplate() {
        return null;
    }

    @GraphQLField
    @GraphQLPrettify
    @GraphQLDescription("Returns the component & xo component of the component presentation.")
    @GraphQLDataFetcher(XoComponentDataFetcher.class)
    public ContentComponent getComponent() {
        return null;
    }

    @GraphQLField
    @GraphQLPrettify
    @GraphQLDescription("Returns the regions for the xo page.")
    @GraphQLDataFetcher(value = XoCPRegionDataFetcher.class, args = PAGE_REGIONS)
    public List<PageRegion> getRegions(
            @GraphQLName(ContentAPIConstants.FILTER_PARAM)
            @GraphQLDescription("the page region filter (optional)")
            String filter) {
        return emptyList();
    }

    @GraphQLField
    @GraphQLPrettify
    @GraphQLDescription("Returns the content of the component presentation.")
    @GraphQLDataFetcher(value = ContentDataFetcher.class)
    public Content getContent(
            @GraphQLName(ContentAPIConstants.RENDER_CONTENT)
            @GraphQLDescription("whether to render dynamic content tags")
            Boolean renderContent) {
        return null;
    }

    @GraphQLField
    @GraphQLPrettify
    @GraphQLDescription("Returns the raw content of the component presentation.")
    @GraphQLDataFetcher(value = ComponentPresentationRawContentDataFetcher.class)
    public RawContent getRawContent(
            @GraphQLName(ContentAPIConstants.RENDER_CONTENT)
            @GraphQLDescription("whether to render dynamic content tags")
            Boolean renderContent) {
        return null;
    }
}
