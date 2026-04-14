package com.arcrm.config;

import com.arcrm.convertor.CustomPageSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Page;

@Configuration
public class JacksonConfig {

    // @Bean
    // public ObjectMapper objectMapper() {
    //     ObjectMapper mapper = new ObjectMapper();

    //     SimpleModule module = new SimpleModule();
    //     module.addSerializer((Class<Page<?>>) (Class<?>) Page.class, new CustomPageSerializer());
    //     mapper.registerModule(module);

    //     return mapper;
    // }
}