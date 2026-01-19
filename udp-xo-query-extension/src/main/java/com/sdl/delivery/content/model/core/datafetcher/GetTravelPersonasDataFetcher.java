package com.sdl.delivery.content.model.core.datafetcher;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sdl.delivery.content.model.core.schema.TravelPersonaResponse;
import com.sdl.delivery.content.model.core.utils.AppPropertiesReader;
import graphql.schema.DataFetchingEnvironment;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GetTravelPersonasDataFetcher extends AbstractDataFetcher<TravelPersonaResponse, TravelPersonaResponse> {

    private static final Logger LOG = LoggerFactory.getLogger(GetTravelPersonasDataFetcher.class);

    public String getName() {
        return "";
    }

    @Override
    public Class<TravelPersonaResponse> getModelClass() {
        return TravelPersonaResponse.class;
    }

    @Override
    public TravelPersonaResponse get(DataFetchingEnvironment environment) throws Exception {

        String aiHost = AppPropertiesReader.getProperty("ai.host");
        String aiScheme = AppPropertiesReader.getProperty("ai.scheme");
        String aiPrefix = AppPropertiesReader.getProperty("ai.prefix");

        Integer age = environment.getArgument("age");
        String bookingBehaviour = environment.getArgument("bookingBehaviour");
        String brandsTargeted = environment.getArgument("brandsTargeted");
        String motivators = environment.getArgument("motivators");
        String primaryRegions = environment.getArgument("primaryRegions");
        String segment = environment.getArgument("segment");
        String travelFrequency = environment.getArgument("travelFrequency");

        OkHttpClient client = new OkHttpClient();

        ObjectMapper mapper = new ObjectMapper();
        ObjectNode json = mapper.createObjectNode();
        json.put("age", age);
        json.put("booking_behaviour", bookingBehaviour);
        json.put("brands_targeted", brandsTargeted);
        json.put("motivators", motivators);
        json.put("primary_regions", primaryRegions);
        json.put("segment", segment);
        json.put("travel_frequency", travelFrequency);

        RequestBody body = RequestBody.create(
                mapper.writeValueAsString(json),
                MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url(aiScheme + "://" + aiHost + "/" + aiPrefix)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();

        TravelPersonaResponse travelPersonaResponse;
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                LOG.error("Travel Personas API failed: {}", response.code());
                return null;
            }

            String responseBody = response.body().string();
            LOG.info("Travel Personas API response: {}", responseBody);

            travelPersonaResponse = mapper.readValue(responseBody, TravelPersonaResponse.class);
        }

        return travelPersonaResponse;

    }

    @Override
    protected boolean isConnection() {
        return false;
    }
}
