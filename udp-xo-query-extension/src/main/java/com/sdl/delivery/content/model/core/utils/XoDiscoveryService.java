package com.sdl.delivery.content.model.core.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sdl.delivery.configuration.Configuration;
import com.sdl.delivery.configuration.ConfigurationException;
import com.sdl.delivery.configuration.xml.XMLConfigurationReaderImpl;
import com.sdl.web.discovery.datalayer.model.EntitiesRegistry;
import com.sdl.web.discovery.registration.ODataClientProvider;
import com.sdl.web.discovery.registration.command.ReadCommand;
import graphql.schema.DataFetchingEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Collections;

import static com.sdl.delivery.content.model.core.utils.XOAPIConstants.CD_STORAGE_CONFIG_FILE;
import static com.sdl.delivery.content.model.core.utils.XOAPIConstants.XO_QUERY_ID;

public class XoDiscoveryService {
    private static final Logger LOG = LoggerFactory.getLogger(XoDiscoveryService.class);

    private static final int MAX_RETRIES = 5;
    private static final long RETRY_DELAY_MS = 2000; // 2 seconds

    public String resolveXoDiscoveryUrl(DataFetchingEnvironment environment) {
        ReadCommand cmd = new ReadCommand();
        String result = null;

        try {
            Configuration configuration = new XMLConfigurationReaderImpl()
                    .readConfiguration(CD_STORAGE_CONFIG_FILE)
                    .getConfiguration("ConfigRepository");

            ODataClientProvider provider = new ODataClientProvider(configuration);

            for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
                try {
                    result = cmd.performCommand(
                            provider,
                            Collections.emptyList(),
                            EntitiesRegistry.ALL_EDM_ENTITIES
                    );
                    if (result != null && !result.isBlank()) {
                        LOG.info("Resolved XO Discovery URL");
                        break; // success
                    }
                } catch (Exception e) {
                    LOG.error("Discovery unreachable.", e);
                    environment.getGraphQlContext().put("error", "Discovery unreachable.");
                }
                try {
                    Thread.sleep(RETRY_DELAY_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }


            return extractQuery(result);

        } catch (ConfigurationException e) {
            LOG.error("CD storage config missing.", e);
            environment.getGraphQlContext().put("error", "CD storage config missing.");
        } catch (IOException e) {
            LOG.error("Discovery unreachable.", e);
            environment.getGraphQlContext().put("error", "Discovery unreachable.");
        } catch (Exception e) {
            LOG.error("Discovery unexpected failure.", e);
            environment.getGraphQlContext().put("error", "Discovery unexpected failure.");
        }
        return null;
    }

    private String extractQuery(String json) throws Exception {

        JsonNode capabilityRoot = new ObjectMapper().readTree(json);

        for (JsonNode node : capabilityRoot) {
            if (node.has("id") && node.get("id").asText().equals(XO_QUERY_ID)) {
                return node.get("uri").asText();        // final XO Query URL
            }
        }
        throw new RuntimeException("XO Capability Not Found!");
    }
}
