package com.sdl.delivery.content.model.core.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sdl.delivery.content.data.ItemData;
import com.sdl.delivery.content.data.parameters.ClaimValue;
import graphql.schema.DataFetchingEnvironment;

import java.util.List;

import static com.sdl.delivery.content.model.core.utils.XOAPIConstants.DEFAULT_MAX_SIZE;

public class XoPageQueryBuilder {

    private static final int PAGE_ID = 64;
    private final ObjectMapper mapper = new ObjectMapper();

    public String buildPayload(DataFetchingEnvironment environment, String region) throws JsonProcessingException {

        ObjectNode root = mapper.createObjectNode();
        ArrayNode criteria = root.putArray("criteriaList");

        addPagePublicationCriteria(environment, criteria);
        addContextDataCriteria(environment, region, criteria);

        ObjectNode attributes = root.putObject("queryAttributes");
        attributes.put("maxSize", DEFAULT_MAX_SIZE);

        return mapper.writeValueAsString(root);
    }

    private void addContextDataCriteria(DataFetchingEnvironment environment, String region, ArrayNode criteria) {

        ItemData page = environment.getSource();
        assert page != null;
        List<ClaimValue> context = page.getContextData();

        if (context == null) {
            return;
        }

        criteria.addObject()
                .put("key", "st_region")
                .put("type", "REGION")
                .putArray("values").add(region);

        for (ClaimValue item : context) {
            String uri = item.getUri();
            String value = item.getValue();

            if (uri == null || value == null) {
                continue;
            }

            if (uri.startsWith("taf:claim:")) {
                String lastSegment = uri.substring(uri.lastIndexOf(":") + 1);
                String triggerKey = "vis_" + lastSegment;

                ObjectNode visitorNode = criteria.addObject();
                visitorNode.put("key", triggerKey);
                visitorNode.put("type", "CUSTOM_PARAMETER");

                ArrayNode values = visitorNode.putArray("values");
                values.add(value);
            }
        }
    }

    private void addPagePublicationCriteria(DataFetchingEnvironment environment, ArrayNode criteria) {

        //PageData page = environment.getSource();

        ItemData page = environment.getSource();
        assert page != null;
        Integer namespaceID = page.getNamespaceId();
        Integer publicationID = page.getPublicationId();
        Integer pageID = page.getItemId();
        //Integer itemType = page.getItemType();

        String cmUri = null;
        if (page.getNamespaceId().equals(1)) {
            cmUri = "tcm:" + publicationID + "-" + pageID + "-" + PAGE_ID;
        }
        if (namespaceID == null || publicationID == null) {
            return;
        }

        criteria.addObject()
                .put("key", "st_publication")
                .put("type", "PUBLICATION")
                .putArray("values").add("tcm:0-" + publicationID + "-1");

        if (cmUri != null) {
            criteria.addObject()
                    .put("key", "st_page")
                    .put("type", "PAGE")
                    .putArray("values").add(cmUri);
        }

    }
}
