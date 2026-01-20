package com.sdl.delivery.content.model.core.schema;

import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;

/**
 * Represents Promotions.
 */
@GraphQLDescription("Represents XO Promotions.")
@GraphQLName("PromotionsBackup")
public class PromotionsBackup {

    @GraphQLField
    private String promotionId;
    @GraphQLField
    private String name;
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
