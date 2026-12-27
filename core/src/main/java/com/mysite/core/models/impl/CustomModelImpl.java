package com.mysite.core.models.impl;

import com.mysite.core.models.CustomModel;
import com.mysite.core.services.MyService;

import org.apache.sling.models.annotations.Default;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import org.apache.sling.api.resource.Resource;

@Model(adaptables = Resource.class, adapters = CustomModel.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL, resourceType = "mysite/components/customcomponent")
@Slf4j
public class CustomModelImpl implements CustomModel {
    @ValueMapValue
    @Default(values = "Default Title")
    @Getter
    private String title;

    @ValueMapValue
    @Default(values = "Default Description")
    @Getter
    private String description;

    @ValueMapValue
    @Getter
    private List<String> propertyName;

    @OSGiService
    private MyService myService;

    public void getMessageService() {
        log.error("Message from MyService: {}", myService.getMessage());
    }
}
