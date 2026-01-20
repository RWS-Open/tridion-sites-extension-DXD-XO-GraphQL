package com.sdl.delivery.content.model.core.dataloader;

import static com.sdl.delivery.spring.provider.ApplicationContextBeanProvider.getBean;

public class XoDataLoaderProvider {

    public XoPageDataLoader getXoPageDataLoader() {
        return getBean(XoPageDataLoader.class);
    }
}
