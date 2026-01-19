package com.sdl.delivery.content.model.core.schema;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLName;

@JsonIgnoreProperties(ignoreUnknown = true)
@GraphQLDescription("Represents XO Page & Components.")
@GraphQLName("XoPageResponse")
public class XoPageResponse {

    /*@GraphQLField
    private int namespaceId;
    @GraphQLField
    private int itemId;
    @GraphQLField
    private int itemType;
    @GraphQLField
    private String title;
    @GraphQLField
    private List<Promotions> promotions;
    @GraphQLField
    private List<Items> items;
    @GraphQLField
    private String itemsTotalCount;
    @GraphQLField
    private List<AttributeTypes> attributeTypes;*/
}
