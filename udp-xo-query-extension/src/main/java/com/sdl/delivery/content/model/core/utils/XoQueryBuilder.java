package com.sdl.delivery.content.model.core.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import graphql.schema.DataFetchingEnvironment;

import static com.sdl.delivery.content.model.core.utils.XOAPIConstants.DEFAULT_MAX_SIZE;

public class XoQueryBuilder {

    private final ObjectMapper mapper = new ObjectMapper();

    public String buildPayload(DataFetchingEnvironment environment) throws JsonProcessingException {
        ObjectNode root = mapper.createObjectNode();
        ArrayNode list = root.putArray("criteriaList");

        addPageCriteria(environment, list);

        root.putObject("queryAttributes").put("maxSize", DEFAULT_MAX_SIZE);
        return mapper.writeValueAsString(root);
    }

    private void addPageCriteria(DataFetchingEnvironment environment, ArrayNode list) {
        Integer namespaceID = environment.getArgument("namespaceId");
        Integer publicationID = environment.getArgument("publicationId");
        Integer pageID = environment.getArgument("pageId");

        if (namespaceID == null || publicationID == null || pageID == null) {
            return;
        }

        list.addObject()
                .put("key", "st_publication")
                .put("type", "PUBLICATION")
                .putArray("values").add("tcm:0-" + publicationID + "-1");

        list.addObject()
                .put("key", "st_page")
                .put("type", "PAGE")
                .putArray("values").add("tcm:" + publicationID + "-" + pageID + "-64");
    }
}
