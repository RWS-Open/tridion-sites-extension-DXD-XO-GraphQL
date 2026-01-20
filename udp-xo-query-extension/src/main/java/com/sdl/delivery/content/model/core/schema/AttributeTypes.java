package com.sdl.delivery.content.model.core.schema;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;

@JsonIgnoreProperties(ignoreUnknown = true)
@GraphQLDescription("Represents XO Promotions.")
@GraphQLName("AttributeTypes")
public class AttributeTypes {

    @GraphQLField
    private String value;
    @GraphQLField
    private String name;
    @GraphQLField
    private String type;
    @GraphQLField
    private String basetype;

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getBasetype() {
        return basetype;
    }

    public void setBasetype(String basetype) {
        this.basetype = basetype;
    }
}
