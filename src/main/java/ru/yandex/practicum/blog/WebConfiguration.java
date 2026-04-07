package ru.yandex.practicum.blog;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import ru.yandex.practicum.blog.configuration.DataSourceConfiguration;

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = {"ru.yandex.practicum.blog"})
@PropertySource("classpath:application.properties")
@Import(DataSourceConfiguration.class)
public class WebConfiguration {}

