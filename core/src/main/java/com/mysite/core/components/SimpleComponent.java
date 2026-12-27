package com.mysite.core.components;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;

import com.mysite.core.services.MyService;

import lombok.extern.slf4j.Slf4j;


@Component
@Slf4j
public class SimpleComponent {
    @Activate
    public void activate() {
        log.error("SimpleComponent activated");
        log.error("Message: {}", getMessage());
    }

    @Deactivate
    public void deactivate() {
        log.error("SimpleComponent deactivated");
    }

    @Reference
    private MyService myService;

    public String getMessage() {
        return myService.getMessage();
    }
}
