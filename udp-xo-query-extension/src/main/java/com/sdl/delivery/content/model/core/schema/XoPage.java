package com.sdl.delivery.content.model.core.schema;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLName;


/**
 * Represents a xo page.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@GraphQLDescription("Represents XO Page & Components.")
@GraphQLName("XoPage")
public class XoPage implements XoContainer, Taggable, Item, XoPageRegion {
}
