package com.hytrip.hotel.config;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.hytrip.hotel.util.GetRequestJsonArgumentResolver;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * @Author: zhong
 * @CreateTime: 2024-07-17  16:48
 * @Description: TODO url忽略大小写
 * @Version: 1.0
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        // 下划线转驼峰处理器
        resolvers.add(new GetRequestJsonArgumentResolver(new ObjectMapper()));
    }

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        AntPathMatcher matcher = new AntPathMatcher();
        matcher.setCaseSensitive(false); // 设置为 false，表示路径匹配器将忽略大小写
        configurer.setPathMatcher(matcher);
    }

}

