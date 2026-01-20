package com.sdl.delivery.content.model.core.dataloader;

import com.google.common.annotations.VisibleForTesting;
import com.sdl.delivery.cache.CacheLoader;
import com.sdl.delivery.cache.ContentCacheRegions;
import com.sdl.delivery.cache.provider.CacheLoaderFactory;
import com.sdl.delivery.content.api.DataLoaderException;
import com.sdl.delivery.content.data.PageData;
import com.sdl.delivery.content.data.parameters.ClaimValue;
import com.sdl.delivery.content.dataloaders.broker.mapper.DataModelsMapper;
import com.sdl.delivery.content.dataloaders.broker.query.data.BrokerPageData;
import com.tridion.ItemTypes;
import com.tridion.configuration.Configuration;
import com.tridion.configuration.ConfigurationHelper;
import com.tridion.configuration.ConfigurationItem;
import com.tridion.storage.StorageManagerFactory;
import com.tridion.storage.dao.QueryDAO;
import com.tridion.storage.namespace.NamespaceService;
import com.tridion.storage.util.DialectUtils;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.sdl.delivery.cache.util.CacheKeyUtils.createKey;
import static com.sdl.delivery.content.dataloaders.broker.utils.BrokerDataLoaderUtils.getDefaultDAO;
import static com.sdl.delivery.content.dataloaders.broker.utils.BrokerDataLoaderUtils.getInternalNamespaceIdByItemType;
import static com.sdl.delivery.content.dataloaders.broker.utils.QueryUtils.escapeUrl;
import static com.sdl.delivery.content.utils.ContentAPIConstants.SpringProfiles.BROKER;
import static com.tridion.storage.StorageTypeMapping.CONTENT_QUERY;
import static java.lang.String.format;

/**
 * Broker Page DataLoader.
 */
@Component
@Profile(BROKER)
public class XoBrokerPageDataLoader implements XoPageDataLoader {

    private CacheLoader<PageData> pageDataCacheLoader;
    private final NamespaceService namespaceService;
    private CacheLoaderFactory cacheLoaderFactory;
    private CacheLoader<List<PageData>> pageDataListCacheLoader;
    private boolean caseSensitiveFindByURL;

    @Autowired
    public XoBrokerPageDataLoader(NamespaceService namespaceService) {
        this.namespaceService = namespaceService;
        Configuration storageConfiguration = StorageManagerFactory.getConfiguration();
        caseSensitiveFindByURL = ConfigurationHelper.getBooleanValue(storageConfiguration,
                ConfigurationItem.FIND_BY_URL_CASE_SENSITIVITY, false);
    }

    XoBrokerPageDataLoader(NamespaceService namespaceService, boolean caseSensitiveFindByURL) {
        this.namespaceService = namespaceService;
        this.caseSensitiveFindByURL = caseSensitiveFindByURL;
    }

    @PostConstruct
    private void init() {
        this.pageDataCacheLoader = cacheLoaderFactory.getCacheLoader(ContentCacheRegions.PAGE);
        this.pageDataListCacheLoader = cacheLoaderFactory.getCacheLoader(ContentCacheRegions.PAGE);
    }

    @Autowired
    public void setCacheLoaderFactory(CacheLoaderFactory cacheLoaderFactory) {
        this.cacheLoaderFactory = cacheLoaderFactory;
    }

    public PageData getXoPageByUrl(int namespaceId, int publicationId, String url, List<ClaimValue> claimValues) {
        Serializable cacheKey = createKey(namespaceId, publicationId, url, claimValues);

        return pageDataCacheLoader.load(
                cacheKey,
                () -> loadXoPageByUrlFromDAO(namespaceId, publicationId, url, claimValues),
                (page) -> {
                    ArrayList<Serializable> evictionKeys = new ArrayList<>();
                    evictionKeys.add(createKey(namespaceId, publicationId));
                    evictionKeys.add(createKey(namespaceId, publicationId, url, claimValues));
                    if (page != null) {
                        evictionKeys.add(createKey(namespaceId, publicationId, page.getItemId()));
                    }
                    return evictionKeys;
                });
    }

    private PageData loadXoPageByUrlFromDAO(
            int baseNamespaceId,
            int publicationId,
            String url,
            List<ClaimValue> claimValues
    ) {
        try {
            QueryDAO queryDAO = getDAO(baseNamespaceId);
            if (queryDAO == null) {
                throw new DataLoaderException("Couldn't get QueryDAO for mapping %s".formatted(CONTENT_QUERY));
            }
            int internalNamespaceId = getInternalNamespaceIdByItemType(baseNamespaceId,
                    ItemTypes.PAGE,
                    namespaceService);
            if (internalNamespaceId < 1) {
                return null;
            }
            Map<String, Object> queryParams = new HashMap<>();
            queryParams.put("namespaceId", internalNamespaceId);
            queryParams.put("publicationId", publicationId);
            queryParams.put("url", escapeUrl(url));
            //queryParams.put("claimValues", claimValues);

            List<BrokerPageData> pageDataList = queryDAO.listQuery(
                    "select new com.sdl.delivery.content.dataloaders.broker.query.data.BrokerPageData(" +
                            "pm.namespaceId, pm.itemId, pm.publicationId, pm.owningPublication, pm.title, " +
                            "pm.creationDate, pm.modificationDate, pm.initialPublishDate, pm.lastPublishDate, " +
                            "pm.url, pm.fileName, pm.templateId, pm.schemaId) " +
                            "from PageMeta pm where " +
                            "pm.entityNamespaceId = :namespaceId and " +
                            "pm.entityPublicationId = :publicationId and " +
                            getUrlPredicate(internalNamespaceId), queryParams);

            Optional<PageData> pageDataOptional = pageDataList.stream()
                    .filter(page -> !caseSensitiveFindByURL || page.getUrl().equals(url))
                    .peek(page -> page.setNamespaceId(baseNamespaceId))
                    .map(DataModelsMapper::mapPageData)
                    .findFirst();
            return pageDataOptional.orElse(null);
        } catch (Exception e) {
            throw new DataLoaderException(format("Unable to retrieve pages by namespace: %d and url: %s",
                    baseNamespaceId, url), e);
        }
    }

    @VisibleForTesting
    QueryDAO getDAO(Integer namespaceId) {
        return (QueryDAO) getDefaultDAO(namespaceId, CONTENT_QUERY);
    }

    private String getUrlPredicate(int namespaceId) {
        if (DialectUtils.isCaseSensitiveDialect(getDAO(namespaceId))) {
            return "lower(pm.url) = :url";
        } else {
            return "pm.url = :url";
        }
    }
}
