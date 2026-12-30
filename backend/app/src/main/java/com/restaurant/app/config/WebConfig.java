package com.restaurant.app.config;

import com.restaurant.app.service.ImagineService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final ImagineService imagineService;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/meniu/**")
                .addResourceLocations(
                        imagineService.getDirector().toUri().toString(),
                        "classpath:/static/images/meniu/");
    }
}