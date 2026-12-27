package com.mysite.core.services.impl;

import org.osgi.service.component.annotations.Component;

import com.mysite.core.services.MyService;

@Component(service = MyService.class)
public class MyServiceImpl implements MyService {

    @Override
    public String getMessage() {
        return "MyServiceImpl message";
    }
}
