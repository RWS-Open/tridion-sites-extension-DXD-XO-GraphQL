package com.sdl.delivery.content.model.core.schema;

import com.sdl.delivery.content.data.PageData;

import java.util.Map;
import java.util.HashMap;

public class XoPageData extends PageData {

    private Map<String, Object> extensionData = new HashMap<String, Object>();

    public Map<String, Object> getExtensionData() {
        return extensionData;
    }

    public void setExtensionData(Map<String, Object> extensionData) {
        this.extensionData = extensionData;
    }

    public void addExtensionData(String key, Object value) {
        this.extensionData.put(key, value);
    }
}
