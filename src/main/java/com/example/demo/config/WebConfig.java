// File: com.example.demo.config/WebConfig.java (Create this file)
package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.HiddenHttpMethodFilter;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // FIX for 405 Method Not Allowed (DELETE)
    @Bean
    public HiddenHttpMethodFilter hiddenHttpMethodFilter() {
        return new HiddenHttpMethodFilter();
    }
    
    // REQUIRED for displaying uploaded images via the URL /photos/
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/photos/**")
                // Make sure this path matches the uploadDir in EventService ("events-photos/")
                .addResourceLocations("file:events-photos/"); 
    }
}