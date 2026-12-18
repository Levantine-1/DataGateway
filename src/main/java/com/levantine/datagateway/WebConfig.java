package com.levantine.datagateway;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    TokenInterceptor tokenInterceptor;

    @Autowired
    AdminTokenInterceptor adminTokenInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Issuing and listing tokens needs the admin secret, not a client token.
        registry.addInterceptor(adminTokenInterceptor).addPathPatterns("/generateToken/**", "/listTokens/**");
        // Everything a client calls needs a valid client token.
        registry.addInterceptor(tokenInterceptor).addPathPatterns("/amIAGoodMouse/**", "/analytics/**");
    }
}
