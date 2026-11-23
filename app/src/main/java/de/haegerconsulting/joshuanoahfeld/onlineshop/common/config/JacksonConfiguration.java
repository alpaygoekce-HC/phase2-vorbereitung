package de.haegerconsulting.joshuanoahfeld.onlineshop.common.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * A configuration for Jackson.
 */
@Configuration
public class JacksonConfiguration {

    /**
     * Returns a mapper for JSON.
     *
     * @return a mapper for JSON
     */
    @Bean
    public JsonMapper jsonMapper() {
        return JsonMapper.builder()
                .visibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY)
                .addModule(new JavaTimeModule())
                .build();
    }

    /**
     * Returns a mapper for XML.
     *
     * @return a mapper for XML
     */
    @Bean
    public XmlMapper xmlMapper() {
        return XmlMapper.builder()
                .visibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY)
                .addModule(new JavaTimeModule())
                .build();
    }
}
