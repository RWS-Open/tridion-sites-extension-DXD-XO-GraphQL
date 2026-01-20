package com.sdl.delivery.content.model.core.datafetcher;

import com.sdl.delivery.content.data.ContentData;
import com.sdl.delivery.content.data.PageData;
import com.sdl.delivery.content.data.PageRegionData;
import com.sdl.delivery.content.data.TemplateData;
import com.sdl.delivery.content.dataloaders.TemplateDataLoader;
import com.tridion.util.CMURI;
import graphql.schema.DataFetchingEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.sdl.delivery.content.dataloaders.broker.mapper.DataModelsMapper.mapJsonData;
import static com.sdl.delivery.content.utils.ContentAPIConstants.RETURN_CHILD_REGION_COMPONENTS;

/**
 * XoPageRegionComponentTemplateDataFetcher.
 */
public class XoPageRegionComponentTemplateDataFetcher extends AbstractListDataFetcher
        <List<TemplateData>, TemplateData> {
    private static final Logger LOG = LoggerFactory.getLogger(XoPageRegionComponentTemplateDataFetcher.class);
    private final PageContentDataFetcher pageContentDataFetcher;

    public XoPageRegionComponentTemplateDataFetcher() {
        this.pageContentDataFetcher = new PageContentDataFetcher();
    }

    public String getName() {
        return "";
    }

    @Override
    public Class<TemplateData> getModelClass() {
        return TemplateData.class;
    }

    @Override
    protected boolean isConnection() {
        return false;
    }

    @Override
    protected List<TemplateData> fetch(DataFetchingEnvironment environment, ExecutionArguments arguments) {
        if (AbstractDataFetcher.getSource(environment) == null) {
            return null;
        }

        boolean returnChildRegionComponents = arguments.getArgument(RETURN_CHILD_REGION_COMPONENTS, false);
        List components = new ArrayList();
        if (AbstractDataFetcher.getSource(environment) instanceof PageData) {
            ContentData contentData = pageContentDataFetcher.get(environment);
            Map content = mapJsonData(contentData.getRawContentData());
            fetchAllChildRegionComponents(components, content, returnChildRegionComponents);
        }

        if (AbstractDataFetcher.getSource(environment) instanceof PageRegionData pageRegion) {
            fetchAllChildRegionComponents(components, pageRegion.getData(), returnChildRegionComponents);
        }

        if (components.isEmpty()) {
            return null;
        }

        boolean isBinaryComponentRequestOnly = isSingleInlineFragment(environment, "BinaryComponent");
        List<TemplateData> templateData = new ArrayList<>(components.size());
        TemplateDataLoader templateDataLoader = getDataLoaderProvider().getTemplateDataLoader();
        for (Object component : components) {
            Map componentLinkInfo = (Map) component;
            try {
                CMURI cmUri = new CMURI((String) componentLinkInfo.get("id"));

                if (isBinaryComponentRequestOnly) {
                    templateData.add(templateDataLoader.getTemplateById(0, 0, 0, 0));
                    //componentData.add(templateDataLoader.getBinaryComponentByUri(cmUri));
                } else {
                    templateData.add(templateDataLoader.getTemplateById(0, 0, 0, 0));
                }

            } catch (ParseException e) {
                // Failed to parse the cm uri of component here but this should never happen.
                LOG.debug("Parse exception when processing region component data.", e);
            }
        }
        return templateData;
    }

    @Override
    protected List<TemplateData> wrap(List<TemplateData> data, ExecutionArguments arguments) {
        return data;
    }

    private static void fetchAllChildRegionComponents(List allComponents, Map content, boolean getChildren) {
        if (content == null || content.isEmpty()) {
            return;
        }
        Object object = content.get("components");
        if (object != null) {
            allComponents.addAll((List) object);
        }
        if (!getChildren) {
            return;
        }
        object = content.get("regions");
        if (object == null) {
            return;
        }
        for (Object region : (List) object) {
            fetchAllChildRegionComponents(allComponents, (Map) region, true);
        }
    }
}
