package com.sdl.delivery.content.model.core.schema;

import com.fasterxml.jackson.annotation.JsonProperty;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;

@GraphQLDescription("Represents Travel Persona.")
@GraphQLName("TravelPersonaResponse")
public class TravelPersonaResponse {

    @GraphQLField
    @JsonProperty("predicted_persona")
    private String predictedPersona;
    @GraphQLField
    private Probabilities probabilities;

    public String getPredictedPersona() {
        return predictedPersona;
    }

    public void setPredictedPersona(String predictedPersona) {
        this.predictedPersona = predictedPersona;
    }

    public Probabilities getProbabilities() {
        return probabilities;
    }

    public void setProbabilities(Probabilities probabilities) {
        this.probabilities = probabilities;
    }

}
