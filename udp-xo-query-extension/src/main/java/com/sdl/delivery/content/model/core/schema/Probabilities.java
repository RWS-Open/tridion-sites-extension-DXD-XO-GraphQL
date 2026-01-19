package com.sdl.delivery.content.model.core.schema;

import com.fasterxml.jackson.annotation.JsonProperty;
import graphql.annotations.annotationTypes.GraphQLField;

public class Probabilities {

    @GraphQLField
    @JsonProperty("Luxury Experience Seeker")
    private Double luxuryExperienceSeeker;
    @GraphQLField
    @JsonProperty("The Business and Bleisure Traveler")
    private Double businessAndBleisureTraveler;
    @GraphQLField
    @JsonProperty("The Family Connector")
    private Double familyConnector;
    @GraphQLField
    @JsonProperty("The Millennial Explorer / Lifestyle Nomad")
    private Double millennialExplorerLifestyleNomad;
    @GraphQLField
    @JsonProperty("The Wellness and Purposeful Traveler")
    private Double wellnessAndPurposefulTraveler;

    public Double getLuxuryExperienceSeeker() {
        return luxuryExperienceSeeker;
    }

    public void setLuxuryExperienceSeeker(Double luxuryExperienceSeeker) {
        this.luxuryExperienceSeeker = luxuryExperienceSeeker;
    }

    public Double getBusinessAndBleisureTraveler() {
        return businessAndBleisureTraveler;
    }

    public void setBusinessAndBleisureTraveler(Double businessAndBleisureTraveler) {
        this.businessAndBleisureTraveler = businessAndBleisureTraveler;
    }

    public Double getFamilyConnector() {
        return familyConnector;
    }

    public void setFamilyConnector(Double familyConnector) {
        this.familyConnector = familyConnector;
    }

    public Double getMillennialExplorerLifestyleNomad() {
        return millennialExplorerLifestyleNomad;
    }

    public void setMillennialExplorerLifestyleNomad(Double millennialExplorerLifestyleNomad) {
        this.millennialExplorerLifestyleNomad = millennialExplorerLifestyleNomad;
    }

    public Double getWellnessAndPurposefulTraveler() {
        return wellnessAndPurposefulTraveler;
    }

    public void setWellnessAndPurposefulTraveler(Double wellnessAndPurposefulTraveler) {
        this.wellnessAndPurposefulTraveler = wellnessAndPurposefulTraveler;
    }
}
