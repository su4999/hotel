package com.hytrip.hotel.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

/**
 * get请求入参转为全小写与json格式，方便适配后续的注解 @JsonProperty(value = "suppliertype")
 * @Author: nick
 * @Date: 2024/4/18 10:02
 * @Description:
 **/
public class GetRequestJsonArgumentResolver implements HandlerMethodArgumentResolver {
    private final ObjectMapper objectMapper;

    public GetRequestJsonArgumentResolver(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(GetRequestJson.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        // 获取请求参数并转换为Map
        Map<String, Object> paramMap = new HashMap<>();
        Iterator<String> paramNames = webRequest.getParameterNames();
        while (paramNames.hasNext()) {
            String paramName = paramNames.next();
            Object o = webRequest.getParameter(paramName);
            paramMap.put(paramName.toLowerCase(Locale.ROOT), o);
        }

        // 将Map转换为指定的对象类型
        Class<?> parameterType = parameter.getParameterType();
        try {
            return objectMapper.convertValue(paramMap, parameterType);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Cannot convert parameter map to type: " + parameterType, e);
        }
    }
}
