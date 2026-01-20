package com.sdl.delivery.content.model.core.schema;

import com.sdl.delivery.content.data.ComponentData;
import com.sdl.delivery.content.data.ComponentPresentationData;
import com.sdl.delivery.content.data.JsonPojo;
import com.sdl.delivery.content.data.PageRegionData;
import com.sdl.delivery.content.data.RawContentData;
import com.sdl.delivery.content.data.TemplateData;

/**
 * ComponentPresentationData.
 */
public class XoComponentPresentationData extends ComponentPresentationData implements JsonPojo {

    private Integer contentId;
    private RawContentData content; // raw content
    private TemplateData template;
    private ComponentData component;
    private PageRegionData pageRegion;

    public Integer getContentId() {
        return contentId;
    }

    public void setContentId(Integer contentId) {
        this.contentId = contentId;
    }

    public RawContentData getContent() {
        return content;
    }

    public void setContent(RawContentData content) {
        this.content = content;
    }

    public TemplateData getTemplate() {
        return template;
    }

    public void setTemplate(TemplateData template) {
        this.template = template;
        setTemplateId(template.getItemId());
    }

    public ComponentData getComponent() {
        return component;
    }

    public void setComponent(ComponentData component) {
        this.component = component;
        this.setComponentId(component.getItemId());
    }

    public PageRegionData getPageRegion() {
        return pageRegion;
    }

    public void setPageRegion(PageRegionData pageRegion) {
        this.pageRegion = pageRegion;
    }
}
