package com.pet.system.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String datasetPath = new File("animals_10_dataset").getAbsolutePath();
        registry.addResourceHandler("/dataset-images/**")
                .addResourceLocations("file:" + datasetPath + "/");
    }
}
