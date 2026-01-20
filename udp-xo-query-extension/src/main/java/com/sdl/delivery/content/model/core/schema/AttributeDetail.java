package com.sdl.delivery.content.model.core.schema;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;


@JsonIgnoreProperties(ignoreUnknown = true)
@GraphQLDescription("Represents XO Promotions Attributes.")
@GraphQLName("AttributeDetail")
public class AttributeDetail {

    @GraphQLField
    private String id;
    @GraphQLField
    private String name;
    @GraphQLField
    private String value;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}






