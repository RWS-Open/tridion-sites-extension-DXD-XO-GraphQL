package com.sdl.delivery.content.model.core.schema;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
@GraphQLDescription("Represents XO Promotions.")
@GraphQLName("Items")
public class Items {

    @GraphQLField
    private String id;
    @GraphQLField
    private UriCriteria componentUri;
    @GraphQLField
    private UriCriteria templateUri;
    @GraphQLField
    private String componentUriAsString;
    @GraphQLField
    private String templateUriAsString;
    private transient Map<String, AttributeDetail> attributes;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public UriCriteria getComponentUri() {
        return componentUri;
    }

    public void setComponentUri(UriCriteria componentUri) {
        this.componentUri = componentUri;
    }

    public UriCriteria getTemplateUri() {
        return templateUri;
    }

    public void setTemplateUri(UriCriteria templateUri) {
        this.templateUri = templateUri;
    }

    public String getComponentUriAsString() {
        return componentUriAsString;
    }

    public void setComponentUriAsString(String componentUriAsString) {
        this.componentUriAsString = componentUriAsString;
    }

    public String getTemplateUriAsString() {
        return templateUriAsString;
    }

    public void setTemplateUriAsString(String templateUriAsString) {
        this.templateUriAsString = templateUriAsString;
    }

    public void setAttributes(Map<String, AttributeDetail> attributes) {
        this.attributes = attributes;
    }

    @GraphQLField
    public List<AttributeDetail> componentDetails() {
        return attributes != null
                ? new ArrayList<>(attributes.values())
                : Collections.emptyList();
    }
}
