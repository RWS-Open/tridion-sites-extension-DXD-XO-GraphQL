package com.sdl.delivery.content.model.core.dataloader;

import com.sdl.delivery.content.data.ComponentPresentationData;
import com.sdl.delivery.content.data.ItemType;
import com.sdl.delivery.content.data.filter.Filter;
import com.sdl.delivery.content.data.filter.PaginationDataFilter;
import com.sdl.delivery.content.data.parameters.SortParam;
import com.sdl.delivery.content.dataloaders.BaseDataLoader;
import com.sdl.delivery.content.model.core.schema.XoComponentPresentationData;

import java.util.Collections;
import java.util.List;

/**
 * ComponentPresentationDataLoader.
 */
public interface XoComponentPresentationDataLoader extends BaseDataLoader {
    /**
     * Resolvable item types for the class.
     */
    List<ItemType> RESOLVABLE_ITEM_TYPES = Collections.singletonList(ItemType.COMPONENT_PRESENTATION);

    default boolean isItemTypeResolvable(ItemType itemType) {
        return RESOLVABLE_ITEM_TYPES.contains(itemType);
    }

    ComponentPresentationData getComponentPresentation(int namespaceId, int publicationId, int componentId,
                                                       int templateId);

    List<XoComponentPresentationData> getComponentPresentations(int namespaceId, int publicationId, int pageId);

    List<ComponentPresentationData> getComponentPresentations(Filter dcpFilter,
                                                              PaginationDataFilter paginationDataFilter,
                                                              SortParam sortParam);

}
