package com.sdl.delivery.content.model.core.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;

public class XoQueryExecute {

    public Request executeXoQuery(
            String bodyJson,
            String xoUrl,
            OkHttpClient client,
            ObjectMapper mapper
    )
            throws Exception {
        RequestBody body = RequestBody.create(bodyJson, MediaType.parse("application/json"));

        return new Request.Builder()
                .url(xoUrl + "/v1/query")
                .post(body)
                .build();
    }
}
