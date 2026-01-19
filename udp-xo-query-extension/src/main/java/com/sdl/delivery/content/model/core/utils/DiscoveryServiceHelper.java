package com.sdl.delivery.content.model.core.utils;

import com.sdl.delivery.configuration.Configuration;
import com.sdl.web.client.configuration.XMLConfigurationReaderImpl;
import com.sdl.web.client.configuration.api.ConfigurationHolder;
import com.sdl.web.discovery.registration.ODataClientProvider;

import static com.sdl.delivery.content.model.core.utils.XOAPIConstants.CD_STORAGE_CONFIG_FILE;

public class DiscoveryServiceHelper {

    public String getXoQueryUrl() throws Exception {

        String xoQueryUrl = null;

        ConfigurationHolder configuration = new XMLConfigurationReaderImpl()
                .readConfiguration(CD_STORAGE_CONFIG_FILE)
                .getConfiguration("ConfigRepository");

        ODataClientProvider provider = new ODataClientProvider((Configuration) configuration);
       return null;
    }
}
