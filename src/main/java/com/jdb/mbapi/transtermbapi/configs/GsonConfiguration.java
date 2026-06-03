package com.jdb.mbapi.transtermbapi.configs;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.Strictness;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GsonConfiguration {
    @Bean
    Gson gson() {
        return new GsonBuilder()
                // .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                // .excludeFieldsWithoutExposeAnnotation()
                // .serializeNulls()
                // .setDateFormat("yyyy-MM-dd HH:mm:ss")
                // .setPrettyPrinting()
                .setStrictness(Strictness.LENIENT)
                .disableHtmlEscaping()
                .create();
    }
}
