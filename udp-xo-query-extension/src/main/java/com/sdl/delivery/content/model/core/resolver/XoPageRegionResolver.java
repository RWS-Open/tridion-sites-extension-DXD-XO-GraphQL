package com.sdl.delivery.content.model.core.resolver;

import com.sdl.delivery.content.api.ContentAPIRuntimeException;
import com.sdl.delivery.content.data.PageRegionData;
import com.sdl.delivery.content.utils.ContentAPIConstants;
import com.tridion.util.CMURI;
import graphql.TypeResolutionEnvironment;
import graphql.schema.GraphQLObjectType;

import java.text.ParseException;
import java.util.Map;

/**
 * XoPageRegionResolver.
 */
public class XoPageRegionResolver extends ContentResolver {

    private static final String XO_PAGE_REGION_TYPENAME = "XoPageRegion";

    @Override
    public GraphQLObjectType getType(TypeResolutionEnvironment env) {
        if (!(env.getObject() instanceof PageRegionData)) {
            throw new ContentAPIRuntimeException("Error resolving xo page region data type from data object: " +
                    env.getObject());
        }

        PageRegionData pageRegionData = env.getObject();

        try {
            Map<?, ?> schemaData = (Map<?, ?>) pageRegionData.getData().get("schema");
            CMURI schemaUri = new CMURI((String) schemaData.get("id"));
            return getType(env, schemaUri, null, ContentAPIConstants.TypeNames.PAGE_REGION_UNTYPED);
        } catch (ParseException e) {
            // If we failed to parse the schema id we can just assume we didn't compile this into our graphQL
            // schema and leave it as an untyped page region.
        }
        return getType(env, ContentAPIConstants.TypeNames.PAGE_REGION_UNTYPED);
    }
}
