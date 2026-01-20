package com.sdl.delivery.content.model.core.schema;

import com.sdl.delivery.content.data.ComponentData;
import com.sdl.delivery.content.data.ComponentPresentationItemData;
import com.sdl.delivery.content.data.JsonPojo;
import com.sdl.delivery.content.data.RawContentData;
import com.sdl.delivery.content.data.TemplateData;

/**
 * ComponentPresentationData.
 */
public class ComponentPresentationData extends ComponentPresentationItemData implements JsonPojo {

    private Integer contentId;
    private RawContentData content; // raw content
    private TemplateData template;
    private ComponentData component;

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

}
