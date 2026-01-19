package com.sdl.delivery.content.model.core.schema;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;

@JsonIgnoreProperties(ignoreUnknown = true)
@GraphQLDescription("Represents XO Promotions Attribute Value.")
@GraphQLName("AttributeValue")
public class AttributeValue {

    @GraphQLField
    private String content;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
