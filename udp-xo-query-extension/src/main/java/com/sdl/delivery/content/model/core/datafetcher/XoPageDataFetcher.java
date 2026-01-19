package com.sdl.delivery.content.model.core.datafetcher;

import com.sdl.delivery.content.data.LinkData;
import com.sdl.delivery.content.data.PageData;
import com.sdl.delivery.content.data.parameters.ClaimValue;
import com.sdl.delivery.content.dataloaders.PageDataLoader;
import com.sdl.delivery.content.model.core.dataloader.XoDataLoaderProvider;
import com.tridion.util.CMURI;
import graphql.GraphQLException;
import graphql.schema.DataFetchingEnvironment;

import java.text.ParseException;
import java.util.List;

import static com.sdl.delivery.content.model.core.utils.CMURIUtils.getPageByUri;
import static com.sdl.delivery.content.utils.ContentAPIConstants.CM_URI;
import static com.sdl.delivery.content.utils.ContentAPIConstants.NAMESPACE_ID;
import static com.sdl.delivery.content.utils.ContentAPIConstants.PAGE_ID;
import static com.sdl.delivery.content.utils.ContentAPIConstants.PUBLICATION_ID;
import static com.sdl.delivery.content.utils.ContentAPIConstants.URL;

/**
 * DataFetcher for XO Page.
 */
public class XoPageDataFetcher extends AbstractEntityDataFetcher<PageData, PageData> {

    private final XoDataLoaderProvider xoProvider = new XoDataLoaderProvider();

    @Override
    public Class<PageData> getModelClass() {
        return PageData.class;
    }

    @Override
    protected PageData fetch(DataFetchingEnvironment environment, ExecutionArguments arguments) {
        PageDataLoader loader = getDataLoaderProvider().getPageDataLoader();

        if (AbstractDataFetcher.getSource(environment) instanceof LinkData linkData) {
            return loader.getPageByUrl(
                    linkData.getNamespaceId(),
                    linkData.getPublicationId(),
                    linkData.getUrl());
        }

        String cmUriString = arguments.getArgument(CM_URI);

        Integer namespaceId = arguments.getArgument(NAMESPACE_ID);
        Integer publicationId = arguments.getArgument(PUBLICATION_ID);
        Integer pageId = arguments.getArgument(PAGE_ID);
        String pageUrl = arguments.getArgument(URL);
        List<ClaimValue> claimValues = arguments.getClaimValues();

        if (namespaceId == null || publicationId == null) {
            throw new GraphQLException("If cmUri argument is missing, namespaceId and publicationId are mandatory.");
        }

        if (pageId != null && pageUrl != null) {
            throw new GraphQLException("Specify only one of the pageId or the pageURL.");
        }
            if (pageId != null) {
                return loader.getPageById(
                        namespaceId,
                        publicationId,
                        pageId
                );
            }
            if (pageUrl != null) {
                return loader.getPageByUrl(
                        namespaceId,
                        publicationId,
                        pageUrl);
            }
            if (cmUriString != null) {
                try {
                    CMURI cmUri = new CMURI(cmUriString);
                    return getPageByUri(cmUri, loader, getDataLoaderProvider().getNamespaceService());
                } catch (ParseException e) {
                    throw new GraphQLException("Invalid page CMURI: '" + cmUriString + "'", e);
                }
            }
            throw new GraphQLException("Missing page ID/URL.");
    }

    @Override
    protected PageData wrap(PageData data, ExecutionArguments arguments) {
        return data;
    }

    public String getName() {
        return "";
    }

    @Override
    protected boolean isConnection() {
        return false;
    }
}
