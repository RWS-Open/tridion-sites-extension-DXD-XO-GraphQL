package com.sdl.delivery.content.model.core.schema;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@GraphQLDescription("Represents XO Promotions.")
@GraphQLName("PromotionsResponse")
public class PromotionsResponse {

    @GraphQLField
    private List<Promotions> promotions;
    @GraphQLField
    private List<Items> items;
    @GraphQLField
    private String itemsTotalCount;
    @GraphQLField
    private List<AttributeTypes> attributeTypes;

    public List<Promotions> getPromotions() {
        return promotions;
    }

    public void setPromotions(List<Promotions> promotions) {
        this.promotions = promotions;
    }

    public List<Items> getItems() {
        return items;
    }

    public void setItems(List<Items> items) {
        this.items = items;
    }

    public String getItemsTotalCount() {
        return itemsTotalCount;
    }

    public void setItemsTotalCount(String itemsTotalCount) {
        this.itemsTotalCount = itemsTotalCount;
    }

    public List<AttributeTypes> getAttributeTypes() {
        return attributeTypes;
    }

    public void setAttributeTypes(List<AttributeTypes> attributeTypes) {
        this.attributeTypes = attributeTypes;
    }
}
