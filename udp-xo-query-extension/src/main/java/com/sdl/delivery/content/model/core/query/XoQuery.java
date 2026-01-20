package com.sdl.delivery.content.model.core.query;

import com.sdl.delivery.content.model.core.datafetcher.GetActivePromotionDataFetcher;
import com.sdl.delivery.content.model.core.datafetcher.GetTravelPersonasDataFetcher;
import com.sdl.delivery.content.model.core.datafetcher.GetXoDetailsDataFetcher;
import com.sdl.delivery.content.model.core.datafetcher.XoPageDataFetcher;
import com.sdl.delivery.content.model.core.datafetcher.XoPromotionDataFetcher;
import com.sdl.delivery.content.model.core.schema.PromotionStatus;
import com.sdl.delivery.content.model.core.schema.TravelPersonaResponse;
import com.sdl.delivery.content.model.core.schema.XoPage;
import com.sdl.delivery.content.model.core.schema.XoPromotion;
import com.sdl.delivery.content.model.core.schema.XoPromotions;
import com.sdl.delivery.content.model.core.schema.parameters.ClaimValue;
import graphql.annotations.annotationTypes.GraphQLDataFetcher;
import graphql.annotations.annotationTypes.GraphQLDescription;
import graphql.annotations.annotationTypes.GraphQLField;
import graphql.annotations.annotationTypes.GraphQLName;
import graphql.annotations.annotationTypes.GraphQLTypeExtension;
import org.slf4j.Logger;

import java.util.List;

import static com.sdl.delivery.content.model.core.utils.XOAPIConstants.AGE;
import static com.sdl.delivery.content.model.core.utils.XOAPIConstants.BOOKING_BEHAVIOUR;
import static com.sdl.delivery.content.model.core.utils.XOAPIConstants.BRANDS_TARGETED;
import static com.sdl.delivery.content.model.core.utils.XOAPIConstants.MOTIVATORS;
import static com.sdl.delivery.content.model.core.utils.XOAPIConstants.NAMESPACE_ID;
import static com.sdl.delivery.content.model.core.utils.XOAPIConstants.PAGE_ID;
import static com.sdl.delivery.content.model.core.utils.XOAPIConstants.PRIMARY_REGIONS;
import static com.sdl.delivery.content.model.core.utils.XOAPIConstants.PROMOTION_ID;
import static com.sdl.delivery.content.model.core.utils.XOAPIConstants.PUBLICATION_ID;
import static com.sdl.delivery.content.model.core.utils.XOAPIConstants.SEGMENT;
import static com.sdl.delivery.content.model.core.utils.XOAPIConstants.TRAVEL_FREQUENCY;
import static com.sdl.delivery.content.utils.ContentAPIConstants.ADF.CONTEXT_DATA;
import static com.sdl.delivery.content.utils.ContentAPIConstants.CM_URI;
import static com.sdl.delivery.content.utils.ContentAPIConstants.URL;
import static org.slf4j.LoggerFactory.getLogger;

@GraphQLTypeExtension(ContentQuery.class)
public class XoQuery {

    private static final Logger LOG = getLogger(XoQuery.class);

    @GraphQLField
    @GraphQLDescription("XO Promotion")
    @GraphQLDataFetcher(XoPromotionDataFetcher.class)
    public XoPromotions xoPromotion() {
        LOG.info("XO Promotion Method Executed");
        return null;
    }

    @GraphQLField
    @GraphQLDescription("Get XO Promotion Details")
    @GraphQLDataFetcher(GetXoDetailsDataFetcher.class)
    public XoPromotion getXOItem(
            @GraphQLName(PROMOTION_ID) @GraphQLDescription("promotion ID") String promotionId) {
        LOG.info("Get XO Item Method Executed");
        return null;
    }

    @GraphQLField
    @GraphQLDescription("Get Active Promotion Details")
    @GraphQLDataFetcher(GetActivePromotionDataFetcher.class)
    public PromotionStatus getActivePromotion(
            @GraphQLName(PROMOTION_ID) @GraphQLDescription("promotion ID") String promotionId) {
        LOG.info("Active Promotion Method Executed");
        return null;
    }

    @GraphQLField
    @GraphQLDescription("Get Travel Personas Details")
    @GraphQLDataFetcher(GetTravelPersonasDataFetcher.class)
    public TravelPersonaResponse getTravelPersonas(
           @GraphQLName(AGE) @GraphQLDescription("age") int age,
           @GraphQLName(BOOKING_BEHAVIOUR) @GraphQLDescription("The Booking Behaviour") String bookingBehaviour,
           @GraphQLName(BRANDS_TARGETED) @GraphQLDescription("Brands Targeted") String brandsTargeted,
           @GraphQLName(MOTIVATORS) @GraphQLDescription("Motivators") String motivators,
           @GraphQLName(PRIMARY_REGIONS) @GraphQLDescription("Primary Regions") String primaryRegions,
           @GraphQLName(SEGMENT) @GraphQLDescription("Segment") String segment,
           @GraphQLName(TRAVEL_FREQUENCY) @GraphQLDescription("Travel Frequency") String travelFrequency) {
        LOG.info("Travel Personas Method Executed");
        return null;
    }

    @GraphQLField
    @GraphQLDescription("Get XO Promotions Details")
    @GraphQLDataFetcher(XoPageDataFetcher.class)
    public XoPage xoPage(
            @GraphQLName(NAMESPACE_ID) @GraphQLDescription("the namespace ID") int namespaceId,
            @GraphQLName(PUBLICATION_ID) @GraphQLDescription("the publication ID") int publicationId,
            @GraphQLName(PAGE_ID) @GraphQLDescription("the page ID") int pageId,
            @GraphQLName(URL) @GraphQLDescription("the page URL path") String pageUrl,
            @GraphQLName(CM_URI) @GraphQLDescription("the page CM URI") String pageCmUri,
            @GraphQLName(CONTEXT_DATA) @GraphQLDescription("the context data") List<ClaimValue> contextData) {
        return null;
    }
}
