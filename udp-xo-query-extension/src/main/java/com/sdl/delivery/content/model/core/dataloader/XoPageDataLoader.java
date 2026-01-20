package com.sdl.delivery.content.model.core.dataloader;

import com.sdl.delivery.content.data.PageData;
import com.sdl.delivery.content.data.parameters.ClaimValue;
import com.sdl.delivery.content.dataloaders.BaseDataLoader;

import java.util.List;

public interface XoPageDataLoader extends BaseDataLoader {

    /**
     * Get page by URL.
     *
     * @param namespaceId   namespace id
     * @param publicationId publication id
     * @param url           pageUrl
     * @return page meta or null
     */
    PageData getXoPageByUrl(int namespaceId, int publicationId, String url, List<ClaimValue> claimValues);
}
