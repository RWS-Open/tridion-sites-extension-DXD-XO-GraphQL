package com.sdl.delivery.content.model.core.transformer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sdl.delivery.content.data.RawContentData;
import com.sdl.delivery.content.data.parameters.ClaimValue;
import com.sdl.delivery.content.model.core.datafetcher.transformer.ModelTransformer;
import com.sdl.delivery.content.model.core.datafetcher.transformer.ModelTransformerException;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class XoPromotionPageTransformer implements ModelTransformer<RawContentData> {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public RawContentData transform(
            DataFetchingEnvironment environment,
            RawContentData entity,
            List<ClaimValue> claimValues
    ) throws ModelTransformerException {

        //entity.setContent(content);
        return null;
    }

    @Override
    public Class<RawContentData> getModelClass() {
        return null;
    }
}
