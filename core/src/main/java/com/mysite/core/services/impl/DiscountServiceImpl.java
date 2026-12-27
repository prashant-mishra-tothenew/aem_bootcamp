package com.mysite.core.services.impl;

import com.mysite.core.services.DiscountService;
import org.osgi.service.component.annotations.Component;

@Component(service = DiscountService.class)
public class DiscountServiceImpl implements DiscountService {
    @Override
    public double getDiscount(double price) {
        return price * 0.1;
    }
}