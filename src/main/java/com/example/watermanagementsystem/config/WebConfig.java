package com.example.watermanagementsystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // 配置LocalDate转换器
    @Bean
    public Converter<String, LocalDate> localDateConverter() {
        return new Converter<String, LocalDate>() {
            @Override
            public LocalDate convert(String source) {
                // 适配前端传递的yyyy-MM-dd格式
                return LocalDate.parse(source, DateTimeFormatter.ISO_LOCAL_DATE);
            }
        };
    }

    // 注册转换器
    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(localDateConverter());
    }
}