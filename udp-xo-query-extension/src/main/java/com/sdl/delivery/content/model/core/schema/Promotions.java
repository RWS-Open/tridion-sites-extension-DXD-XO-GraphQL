package com.sdl.delivery.content.model.core.schema;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@GraphQLDescription("Represents XO Promotions.")
@GraphQLName("Promotions")
public class Promotions {

    @GraphQLField
    private String promotionId;
    @GraphQLField
    private String name;
    @GraphQLField
    private List<Items> items;
    @GraphQLField
    private List<String> regions;
    @GraphQLField
    private String instanceId;
    @GraphQLField
    private int promotionRank;
    @GraphQLField
    private String regionsAsString;

    public String getPromotionId() {
        return promotionId;
    }

    public void setPromotionId(String promotionId) {
        this.promotionId = promotionId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Items> getItems() {
        return items;
    }

    public void setItems(List<Items> items) {
        this.items = items;
    }

    public List<String> getRegions() {
        return regions;
    }

    public void setRegions(List<String> regions) {
        this.regions = regions;
    }

    public String getInstanceId() {
        return instanceId;
    }

    public void setInstanceId(String instanceId) {
        this.instanceId = instanceId;
    }

    public int getPromotionRank() {
        return promotionRank;
    }

    public void setPromotionRank(int promotionRank) {
        this.promotionRank = promotionRank;
    }

    public String getRegionsAsString() {
        return regionsAsString;
    }

    public void setRegionsAsString(String regionsAsString) {
        this.regionsAsString = regionsAsString;
    }
}
