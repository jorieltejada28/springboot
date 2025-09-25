package com.example.demo.config;

import com.example.demo.security.JwtFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<JwtFilter> jwtFilter() {
        FilterRegistrationBean<JwtFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new JwtFilter());

        // Use an array of URL patterns
        String[] protectedUrls = { "/api/v3/users" };
        registrationBean.addUrlPatterns(protectedUrls);

        registrationBean.setOrder(1);
        return registrationBean;
    }
}
