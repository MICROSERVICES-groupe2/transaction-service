package com.inf462.transaction.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.core.StandardReflectionParameterNameDiscoverer;

@Configuration
public class ParameterNameDiscovererConfig {

    @Bean
    @Primary
    public ParameterNameDiscoverer primaryParameterNameDiscoverer() {
        return new StandardReflectionParameterNameDiscoverer();
    }
}
