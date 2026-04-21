package com.hytrip.hotel.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.NameValuePair;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.config.CookieSpecs;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustStrategy;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.util.EntityUtils;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通用http调用工具
 * //todo 考虑使用线程池
 * @author yi
 */
@Slf4j
public class HttpClient {

//    private static final Logger log = LoggerFactory.getLogger(HttpClient.class);

    private static  RequestConfig requestConfig;

    private static  RequestConfig uploadConfig;
    private static SSLConnectionSocketFactory sslsf;

    static {
        try {
            SSLContext sslContext = SSLContexts.custom().loadTrustMaterial(null, new TrustStrategy() {
                // 忽略证书校验
                @Override
                public boolean isTrusted(X509Certificate[] x509Certificates, String s) throws CertificateException {
                    return true;
                }
            }).build();
//            HttpHost proxy = new HttpHost("127.0.0.1", 7890);
            requestConfig = RequestConfig.custom()
//                    .setProxy(proxy)
                    .setConnectTimeout(3600000)
                    .setSocketTimeout(3600000)
                    .setConnectionRequestTimeout(30000)
                    .setCookieSpec(CookieSpecs.STANDARD)//避免返回的cookiee无效
                    .build();

            uploadConfig = RequestConfig.custom()
                    // 客户端和服务器建立连接的timeout
                    .setConnectTimeout(1000*60*20)
                    // 指从连接池获取连接的timeout
                    .setConnectionRequestTimeout(6000)
                    // 客户端从服务器读取数据的timeout
                    .setSocketTimeout(1000*60*20)
                    .build();
             sslsf = new SSLConnectionSocketFactory(
                    sslContext,
                    new String[] { "TLSv1.2"},
                    null,
                    SSLConnectionSocketFactory.getDefaultHostnameVerifier());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * map转换
     */
    public static Map<String, String> convertMap(JSONObject jsonObject) throws Exception{
        Map<String, Object> innerMap = jsonObject.getInnerMap();
        Map<String, String> map = convertMap(innerMap);
        return map;
    }

    /**
     * map转换
     */
    public static Map<String, String> convertMap(Map<String, Object> objectMap) throws Exception{
        Map<String, String> map = new HashMap<>();
        for(Map.Entry<String, Object> entries : objectMap.entrySet()){
            map.put(entries.getKey(),null == entries.getValue() ? null : String.valueOf(entries.getValue()));
        }
        return map;
    }

    public static Map<String,String> getCookie(String uri, List<NameValuePair> parameters,Map<String,String> headers) {
        HttpGet httpGet = new HttpGet(uri);
        httpGet.setConfig(requestConfig);
        CloseableHttpClient httpClient = null;
        CloseableHttpResponse response = null;

        Map<String,String> list = new HashMap<>();
        String param = null;
        try {
            if (parameters==null){
                //build get uri with params
                httpGet.setURI(new URIBuilder(httpGet.getURI().toString()).build());
            }else {
                param = EntityUtils.toString(new UrlEncodedFormEntity(parameters));
                //build get uri with params
                httpGet.setURI(new URIBuilder(httpGet.getURI().toString()+ "?" + param).build());
            }

//            httpClient = HttpClients.createDefault();
            httpClient = HttpClients.custom().setSSLSocketFactory(sslsf).build();


            if(headers !=null&&!headers.isEmpty()){
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    httpGet.addHeader(entry.getKey(),entry.getValue());

                }
            }
            response = httpClient.execute(httpGet);

            if (response.getStatusLine().getStatusCode() == 200) {
                Header[] header = response.getHeaders("Set-Cookie");
                for (Header o:header){
//                    String name = o.getName();
                    String value = o.getValue();
                    String[] cookies = value.split(";");

                    for (String s:cookies){

                        if (s.contains("rid=")){
                            list.put("rid",s.split("=")[1]);
                            log.debug("rid :  "+s.split("=")[1]);
                            break;
                        }
                        if (s.contains("rid.sig=")){
                            list.put("rid.sig",s.split("=")[1]);
                            log.debug("rid.sig :  "+s.split("=")[1]);
                            break;
                        }
                    }
                }

            }else{
                log.error("Http 响应状态码："+response.getStatusLine().getStatusCode());
                throw new HttpClientException("请求失败 状态码：{}",response.getStatusLine().getStatusCode());
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new HttpClientException("发送请求失败 url:{}",httpGet.getURI());
        }finally{
            try{
                if(response != null)
                    response.close();
                if(httpClient != null)
                    httpClient.close();
            }catch(IOException e){
                e.printStackTrace();
            }
        }
        return list;
    }

    public static String doGet(String url, Map<String, String> param,Map<String, String> headers,String ip,Integer port) throws HttpClientException{

        // 创建Httpclient对象
//        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpHost proxy = new HttpHost(ip, port);
        requestConfig = RequestConfig.custom()
                .setProxy(proxy)
                .setConnectTimeout(3600000)
                .setSocketTimeout(3600000)
                .setConnectionRequestTimeout(30000)
                .setCookieSpec(CookieSpecs.STANDARD)//避免返回的cookiee无效
                .build();

        CloseableHttpClient httpClient = HttpClients.custom().setSSLSocketFactory(sslsf).build();

        String resultString = "";
        CloseableHttpResponse response = null;
        try {
            // 创建uri
            URIBuilder builder = new URIBuilder(url);
            if (param != null) {
                for (String key : param.keySet()) {

                    builder.addParameter(key, param.get(key));
                }
            }



            URI uri = builder.build();
            log.debug("-->>Http GET请求地址："+url);
            if(param != null){
                log.debug("-->>Http 请求参数："+param.toString());
            }

            // 创建http GET请求
            HttpGet httpGet = new HttpGet(uri);

            if(headers !=null && !headers.isEmpty()){
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    httpGet.addHeader(entry.getKey(),entry.getValue());

                }
            }
            httpGet.setConfig(requestConfig);

            // 执行请求
            response = httpClient.execute(httpGet);

//            List<Cookie> cookies = cookieStore.getCookies();
//            System.out.println(cookies.toString());
//            httpGet.getHeaders("")
//            List<Cookie> cookies = cookieStore.getCookies();
            // 判断返回状态是否为200
            if (response.getStatusLine().getStatusCode() == 200 || response.getStatusLine().getStatusCode() == 203) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
                log.debug("Http 响应内容："+resultString);
            }else{
                log.error("Http 响应状态码："+response.getStatusLine().getStatusCode());
                throw new HttpClientException("请求失败 状态码：{}",response.getStatusLine().getStatusCode());
            }

        } catch (IOException | URISyntaxException e) {
            log.error("Http 发送请求异常 url:{}",url,e);
            throw new HttpClientException("发送请求失败 url:{},内容是==" + e.getMessage() ,url);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
                httpClient.close();
            } catch (IOException e) {
                log.error("Http 关闭流异常",e);
            }
        }
        return resultString;
    }

    public static String doGet(String url, Map<String, String> param,Map<String, String> headers) throws HttpClientException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpResponse response = null;

        try {
            // 构建请求参数
            URIBuilder builder = new URIBuilder(url);
            if (param != null) {
                for (String key : param.keySet()) {
                    builder.addParameter(key, param.get(key));
                }
            }
            URI uri = builder.build();

            // 创建 HttpGet 请求
            HttpGet httpGet = new HttpGet(uri);
            if (headers != null && !headers.isEmpty()) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    httpGet.addHeader(entry.getKey(), entry.getValue());
                }
            }

            // 执行请求
            response = httpClient.execute(httpGet);
            if (response.getStatusLine().getStatusCode() == 200 || response.getStatusLine().getStatusCode() == 203) {
                String resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
                return resultString;
            } else {
                log.error("Http 响应状态码：" + response.getStatusLine().getStatusCode());
                throw new HttpClientException("请求失败 状态码：{}", response.getStatusLine().getStatusCode());
            }
        } catch (IOException | URISyntaxException e) {
            log.error("Http 发送请求异常 url:{}", url, e);
            throw new HttpClientException("发送请求失败 url:{}，内容是==" + e.getMessage(), url);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
                httpClient.close();
            } catch (IOException e) {
                log.error("Http 关闭流异常", e);
            }
        }
    }

    public static JSONObject doGetJson(String url, Map<String, String> param,Map<String, String> headers,String ip,Integer port) throws HttpClientException {

        // 创建Httpclient对象
//        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpHost proxy = new HttpHost(ip, port);
        requestConfig = RequestConfig.custom()
                .setProxy(proxy)
                .setConnectTimeout(3600000)
                .setSocketTimeout(3600000)
                .setConnectionRequestTimeout(10000)
                .setCookieSpec(CookieSpecs.STANDARD)//避免返回的cookiee无效
                .build();

        CloseableHttpClient httpClient = HttpClients.custom().setSSLSocketFactory(sslsf).build();

        String resultString = "";
        CloseableHttpResponse response = null;
        try {
            // 创建uri
            URIBuilder builder = new URIBuilder(url);
            if (param != null) {
                for (String key : param.keySet()) {

                    builder.addParameter(key, param.get(key));
                }
            }



            URI uri = builder.build();
            log.debug("-->>Http GET请求地址："+url);
            if(param != null){
                log.debug("-->>Http 请求参数："+param.toString());
            }

            // 创建http GET请求
            HttpGet httpGet = new HttpGet(uri);

            if(headers !=null && !headers.isEmpty()){
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    httpGet.addHeader(entry.getKey(),entry.getValue());

                }
            }
            httpGet.setConfig(requestConfig);

            // 执行请求
            response = httpClient.execute(httpGet);

            // 判断返回状态是否为200
            if (response.getStatusLine().getStatusCode() == 200 || response.getStatusLine().getStatusCode() == 203) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
                log.debug("Http 响应内容："+resultString);
            }else{
                log.error("Http 响应状态码："+response.getStatusLine().getStatusCode());
                throw new HttpClientException("请求失败 状态码：{}",response.getStatusLine().getStatusCode());
            }

        } catch (IOException | URISyntaxException e) {
            log.error("Http 发送请求异常 url:{}",url,e);
            throw new HttpClientException("发送请求失败 url:{},内容是==" + e.getMessage() ,url);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
                httpClient.close();
            } catch (IOException e) {
                log.error("Http 关闭流异常",e);
            }
        }
        return JSONObject.parseObject(resultString);
    }

    public static JSONObject doGetJson(String url, Map<String, String> param, Map<String, String> headers) throws HttpClientException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpResponse response = null;
        JSONObject jsonObject = null;

        try {
            // 构建请求参数
            URIBuilder builder = new URIBuilder(url);
            if (param != null) {
                for (String key : param.keySet()) {
                    builder.addParameter(key, param.get(key));
                }
            }
            URI uri = builder.build();

            // 创建 HttpGet 请求
            HttpGet httpGet = new HttpGet(uri);
            if (headers != null && !headers.isEmpty()) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    httpGet.addHeader(entry.getKey(), entry.getValue());
                }
            }

            // 执行请求
            response = httpClient.execute(httpGet);
            if (response.getStatusLine().getStatusCode() == 200 || response.getStatusLine().getStatusCode() == 203) {
                String resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
                jsonObject = JSONObject.parseObject(resultString); // 假设使用 fastjson
            } else {
                log.error("Http 响应状态码：" + response.getStatusLine().getStatusCode());
                throw new HttpClientException("请求失败 状态码：{}", response.getStatusLine().getStatusCode());
            }
        } catch (IOException | URISyntaxException e) {
            log.error("Http 发送请求异常 url:{}", url, e);
            throw new HttpClientException("发送请求失败 url:{}，内容是==" + e.getMessage(), url);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
                httpClient.close();
            } catch (IOException e) {
                log.error("Http 关闭流异常", e);
            }
        }

        return jsonObject;
    }


    public static String doGets(String uri, List<NameValuePair> parameters,Map<String,String> headers) {
        HttpGet httpGet = new HttpGet(uri);
//        HttpHost proxy = new HttpHost("127.0.0.1", 7890);
//        RequestConfig requestConfig = RequestConfig.custom()
//                .setProxy(proxy)
//                .setConnectTimeout(3600000)
//                .setSocketTimeout(3600000)
//                .setConnectionRequestTimeout(3000)
//                .build();
        httpGet.setConfig(requestConfig);
        String param = null;
        try {
            param = EntityUtils.toString(new UrlEncodedFormEntity(parameters));
            //build get uri with params
            httpGet.setURI(new URIBuilder(httpGet.getURI().toString()+ "?" + param).build());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sendHttpGet(httpGet,headers);
    }

    private static String sendHttpGet(HttpGet httpGet,Map<String,String> headers){
        CloseableHttpClient httpClient = null;
        CloseableHttpResponse response = null;
        HttpEntity entity = null;
        String responseContent = null;
        try{
//            httpClient = HttpClients.createDefault();
            httpClient = HttpClients.custom().setSSLSocketFactory(sslsf).build();
            if(headers !=null && !headers.isEmpty()){
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    httpGet.addHeader(entry.getKey(),entry.getValue());

                }
            }

//            httpGet.setHeader("Cookie","mkt=/cn/zh/; STORAGE_PREFERENCES={\"STRICTLY_NECESSARY\":true,\"PERFORMANCE\":false,\"FUNCTIONAL\":false,\"TARGETING\":false,\"SOCIAL_MEDIA\":false,\"PIXEL\":false,\"__VERSION\":2}; RY_COOKIE_CONSENT=true; agso=AeBl7O0BAJeoXs_RRNxIkJjjndVPluA.; agsd=mB40c5Hy9_o64C5V_js1-1tuLUldjbXS1dBiTicPXMcorf4W; agsn=tHmi7OjEpOyw6jECGk9yu3nJvwFNy-WCtOpIktpd-zo.; fr-correlation-id=45c650f4-8e3a-4a13-aff2-15dc25b7ff9c; rid=79b50c1e-9a79-4996-91cf-dd193a2d4143; agssn=AaEnsmQBANJ3mqD2RtxIKCXXJw..; myRyanairID=; .AspNetCore.Session=CfDJ8LkkvwUUyXNHhSHwNsgwRI2LhAsqzfVlLYTwvFOuMRpxjX5XW%2FZzwaX5Y1yGOvmqCQaNN4vtleKlyzlaRkh6hRe5t%2F2uURy%2BRmQL2f2jNwOVNcOi4bkeHJfGfXcUs7ngcUl%2BuNEBIdsNyvl7eL%2Bt4zIZ%2Fn84Hw0oBO1x8kaaB8DR; rid.sig=jyna6R42wntYgoTpqvxHMK7H+KyM6xLed+9I3KsvYZaVt7P36AL6zp9dGFPu5uVxaIiFpNXrszr+LfNCdY3IT3oCSYLeNv/ujtjsDqOzkY5JmUFsCdAEz3kpPbhCUwiArp5oaa75tpJtO3kFwYQ8l0DbH67AtcN/PMbniLsiM5qn+2AjrrtoNJicE3ZQwFHVipe4lWPSRfq2OIyUrlFhwEDt20+wCX7l1mCubNXtG6nZrUA07sFUFhn4RUxnjwjJ6d9qjjBasXLvYSqyYN7UaUSwHzirQE2ciyD5buw4EwYORQB3Csg0NFMWYIqcFiHntZAjzzfszDyVs8uQbgrXxgLUO/FY3qIq8+XPssixJgKdMDG6CcCAMap17gqyoOkv1X8v7IhjJIYkNQV6tnauw5y6fRyNEejpdyVkONbAOk+G3bMi4aEzPjPQ3oPQdhr8wXprSbtvICFIbLdCTwNWnMt3f6AO0blcohJWRP539g507R8Xcen5jLOieoObTlJsX/KLj2xg1KIWzTJENRwOaS/VtQCmzrYejHpFljKlMH2jLBZLmSD75zOTrP8AmM/WSZL24CG89AGPJMJqUuTGkLQuXc+fnqQVP6Q5d2qrPK5D+ktAjBucMpfLmwGOuKWiH7nTajkfdfP8CPrGVMk7hWGvDetOJq8SYHjDtYaLqB8dE0Dl+gDMJ13XzVhSX1JB0mdAMu0k6glSSp/vcBTOBph1qVgdBCYFiZnkmPCROUp9qIpZsvUC4Ra6llF0xSL6iRqdzFPbxV2Eyn0vUM+4dMXutTv7LykbG8BlxeY9x0Qv/dHRCNkGO8kSUJKHsqnckqrlAfrDrB+8gZMQvhv96sxVvDq3/UNntYTcNaxv2+QiRX3a5mpCk0Nsoln0oPUgyajqb+nizijvLm8TqyCXXK+qk7ULLNE4ZGeIzQvpBx7mMbSHc2vsCLDAVS+s0ptJCAbo6odKgzAFNKdJGNOmQ/b93tfoT91C4hPplwH2sd5H3JJfKNqE8si0bMdZuomFSTytc5zvfY8jyTkH1VTHOCweBlGdY3E76y9ZiSiAsmANUuWeZU4Mcc73TIPjF7QhmqfCShfP/HaErpy5kVpnAw7LPm28hQhsNQpjIR57flRmrYprGwrUmUqiU/cf1oRFXjMnHHcPdzn9D0FqbdKhyCzZR2ConVU4bvq38zopsxyzyVpl2iwVeCzudprq+sOk");
            response = httpClient.execute(httpGet);
            if (response.getStatusLine().getStatusCode() == 200) {
                entity = response.getEntity();
                responseContent = EntityUtils.toString(entity, "UTF-8");
                log.debug("Http 响应内容："+responseContent);
            }else{
                log.error("Http 响应状态码："+response.getStatusLine().getStatusCode());
                throw new HttpClientException("请求失败 状态码：{}",response.getStatusLine().getStatusCode());
            }
        }catch(Exception e){
            e.printStackTrace();
            throw new HttpClientException("发送请求失败 url:{}",httpGet.getURI());
        }finally{
            try{
                if(response != null)
                    response.close();
                if(httpClient != null)
                    httpClient.close();
            }catch(IOException e){
                e.printStackTrace();
            }
        }
        return responseContent;
    }
    /**
     * 发送post请求，上传byte
     * POST binary
     * @param url 请求地址，不拼接
     * @return
     */
    public static JSONObject doPostBinaryBody(String url,byte[] bytes,String fileName) throws HttpClientException{
        // 创建Httpclient对象
//        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpClient httpClient = HttpClients.custom().setSSLSocketFactory(sslsf).build();
        CloseableHttpResponse response = null;
        String resultString = "";
        try {
            // 创建Http Post请求
            log.debug("-->>Http POST请求地址："+url);

            HttpPost httpPost = new HttpPost(url);
            httpPost.setConfig(uploadConfig);
            // 创建参数列表

            MultipartEntityBuilder multipartEntityBuilder = MultipartEntityBuilder.create();
			// TODO:这个video自己填，因为这个方法非常少用，是我用来上传视频的，所以这里写死了
            multipartEntityBuilder.addBinaryBody("video", bytes, ContentType.MULTIPART_FORM_DATA,fileName );

            httpPost.setEntity(multipartEntityBuilder.build());
            // 执行http请求
            response = httpClient.execute(httpPost);
            // 判断返回状态是否为200
            if (response.getStatusLine().getStatusCode() == 200) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
                log.debug("Http 响应内容："+resultString);
            }else{
                log.error("Http 响应状态码："+response.getStatusLine().getStatusCode());
                throw new HttpClientException("请求失败 状态码：{}",response.getStatusLine().getStatusCode());
            }
        } catch (Exception e) {
            log.error("Http 发送请求异常 url:{}",url,e);
            throw new HttpClientException("发送请求失败 url:{}",url);
        } finally {
            try {
                response.close();
            } catch (IOException e) {
                log.error("Http 关闭流异常",e);
            }
        }
        return JSONObject.parseObject(resultString);
    }

    /**
     * 发送post请求，form-data数据传输
     * POST multipart/form-data
     * @param url 请求地址
     * @return 返回json数据
     */
    public static JSONObject doPostFormData(String url,Map<String, String> formData) throws HttpClientException{
        // 创建Httpclient对象
        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpResponse response = null;
        String resultString = "";
        try {
            // 创建Http Post请求
            log.debug("-->>Http POST请求地址："+url);

            HttpPost httpPost = new HttpPost(url);
            httpPost.setConfig(requestConfig);
            // 创建参数列表
//            httpPost.setHeader("Content-Type", "multipart/form-data;charset=utf-8"); // 报错
            MultipartEntityBuilder multipartEntityBuilder = MultipartEntityBuilder.create();
            if (formData != null) {
                log.debug("-->>Http POST form-data内容："+ JSON.toJSONString(formData));
                for (String key : formData.keySet()) {
                    multipartEntityBuilder.addTextBody(key,formData.get(key), ContentType.MULTIPART_FORM_DATA);
                }
            }

            httpPost.setEntity(multipartEntityBuilder.build());
            // 执行http请求
            response = httpClient.execute(httpPost);
            // 判断返回状态是否为200
            if (response.getStatusLine().getStatusCode() == 200) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
                log.debug("Http 响应内容："+resultString);
            }else{
                log.error("Http 响应状态码："+response.getStatusLine().getStatusCode());
                throw new HttpClientException("请求失败 状态码：{}",response.getStatusLine().getStatusCode());
            }
        } catch (Exception e) {
            log.error("Http 发送请求异常",e);
            throw new HttpClientException("发送请求失败 url:{}",url);
        } finally {
            try {
                response.close();
            } catch (IOException e) {
                log.error("Http 关闭流异常",e);
            }
        }
        return JSONObject.parseObject(resultString);
    }

    /**
     * 发送post请求，接收json响应数据
     * POST application/x-www-form-urlencoded
     * @param url 请求地址，不拼接
     * @param param 表单query参数
     * @return
     */
    public static JSONObject doPost(String url, Map<String, String> param) throws HttpClientException{








        // 创建Httpclient对象
//        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpClient httpClient = HttpClients.custom().setSSLSocketFactory(sslsf).build();
        CloseableHttpResponse response = null;
        String resultString = "";
        try {
            // 创建Http Post请求
            log.debug("-->>Http POST请求地址："+url);
            if (null != param){
                log.debug("-->>Http 请求参数："+param.toString());
            }

            HttpPost httpPost = new HttpPost(url);
            httpPost.setConfig(requestConfig);
            // 创建参数列表
            if (param != null) {
                List<NameValuePair> paramList = new ArrayList<>();
                for (String key : param.keySet()) {
                    paramList.add(new BasicNameValuePair(key, param.get(key)));
                }
                // 模拟表单
                UrlEncodedFormEntity entity = new UrlEncodedFormEntity(paramList);
                httpPost.setEntity(entity);
            }


            // 执行http请求
            response = httpClient.execute(httpPost);
            // 判断返回状态是否为200
            if (response.getStatusLine().getStatusCode() == 200) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
                log.debug("Http 响应内容："+resultString);
            }else{
                log.error("Http 响应状态码："+response.getStatusLine().getStatusCode());
                throw new HttpClientException("请求失败 状态码：{}",response.getStatusLine().getStatusCode());
            }
        } catch (Exception e) {
            log.error("Http 发送请求异常 url:{}",url,e);
            throw new HttpClientException("发送请求失败 url:{}",url);
        } finally {
            try {
                response.close();
            } catch (IOException e) {
                log.error("Http 关闭流异常",e);
            }
        }
        return JSONObject.parseObject(resultString);
    }

    /**
     * 发送post请求，接收json响应数据
     *  POST application/json
     * @param url 请求地址
     * @param json json入参
     * @return
     */
    public static JSONObject doPostJson(String url, String json,Map<String,String> headers,String ip,Integer port){
        HttpHost proxy = new HttpHost(ip, port);
        requestConfig = RequestConfig.custom()
                .setProxy(proxy)
                .setConnectTimeout(3600000)
                .setSocketTimeout(3600000)
                .setConnectionRequestTimeout(10000)
                .setCookieSpec(CookieSpecs.STANDARD)//避免返回的cookiee无效
                .build();

        if(StringUtils.isBlank(json)){
            log.error("-->>Http POST发送json数据，json不能为空，url:"+url);
            return null;
        }
        CloseableHttpClient httpClient = HttpClients.custom().setSSLSocketFactory(sslsf).build();
        CloseableHttpResponse response = null;
        String resultString = "";
        try {
//            log.debug("-->>Http POST请求地址："+url);
//            log.debug("-->>Http 请求参数："+json);
            // 创建Http Post请求
            HttpPost httpPost = new HttpPost(url);
            httpPost.setConfig(requestConfig);
            // 创建请求内容
            StringEntity entity = new StringEntity(json, ContentType.APPLICATION_JSON);
            httpPost.setEntity(entity);
            if(headers != null){
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    httpPost.addHeader(entry.getKey(),entry.getValue());

                }
            }

            // 执行http请求
            response = httpClient.execute(httpPost);
            // 判断返回状态是否为200
            if (response.getStatusLine().getStatusCode() == 200) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
//                log.info("=====Http 响应内容正常=====");
                log.debug("Http 响应内容："+ resultString);
            }else{
//                log.error("Http 响应状态码："+response.getStatusLine().getStatusCode());
//                log.info(EntityUtils.toString(response.getEntity(), "UTF-8"));
                throw new HttpClientException("错误内容是：", EntityUtils.toString(response.getEntity(), "UTF-8"));
            }
        } catch (Exception e) {
//            log.error("Http 发送请求异常 url:{}",url,e);
            throw new HttpClientException("发送请求失败! {}",HttpClientException.getErrorContent(e));
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
                httpClient.close();
            } catch (IOException e) {
                log.error("Http 关闭流异常",e);
            }
        }
        return JSONObject.parseObject(resultString);
    }

    /**
     * 发送post请求，接收json响应数据
     *  POST application/json
     * @param url 请求地址
     * @param json json入参
     * @return
     */
    public static JSONObject doPostJson(String url, String json,Map<String,String> headers){
        if(StringUtils.isBlank(json)){
            log.error("-->>Http POST发送json数据，json不能为空，url:"+url);
            return null;
        }
        CloseableHttpClient httpClient = HttpClients.custom().setSSLSocketFactory(sslsf).build();
        CloseableHttpResponse response = null;
        String resultString = "";
        try {
            log.debug("-->>Http POST请求地址："+url);
            log.debug("-->>Http 请求参数："+json);
            // 创建Http Post请求
            HttpPost httpPost = new HttpPost(url);
            httpPost.setConfig(requestConfig);
            // 创建请求内容
            StringEntity entity = new StringEntity(json, ContentType.APPLICATION_JSON);
            httpPost.setEntity(entity);

            if(headers != null){
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    httpPost.addHeader(entry.getKey(),entry.getValue());

                }
            }

            // 执行http请求
            response = httpClient.execute(httpPost);
            // 判断返回状态是否为200
            if (response.getStatusLine().getStatusCode() == 200) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
            }else{
                String result = "{ response: " + EntityUtils.toString(response.getEntity(), "UTF-8") +"}" ;
                return JSONObject.parseObject(result);
//                throw new Exception("请求失败 状态码：{},返回的错误信息是" + EntityUtils.toString(response.getEntity(), "UTF-8"),response.getStatusLine().getStatusCode());
            }
        } catch (Exception e) {
            log.error("请求异常！");
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
                httpClient.close();
            } catch (IOException e) {
                log.error("Http 关闭流异常",e);
            }
        }
        return JSONObject.parseObject(resultString);
    }

    /**
     * 发送post请求，接收json响应数据,同时不处理404响应代码
     *  POST application/json
     * @param url 请求地址
     * @param json json入参
     * @return
     */
    public static JSONObject doPostJsonInto404(String url, String json,Map<String,String> headers,String ip,Integer port) throws HttpClientException {
        HttpHost proxy = new HttpHost(ip, port);
        requestConfig = RequestConfig.custom()
                .setProxy(proxy)
                .setConnectTimeout(3600000)
                .setSocketTimeout(3600000)
                .setConnectionRequestTimeout(10000)
                .setCookieSpec(CookieSpecs.STANDARD)//避免返回的cookiee无效
                .build();

        if(StringUtils.isBlank(json)){
            log.error("-->>Http POST发送json数据，json不能为空，url:"+url);
            return null;
        }
        CloseableHttpClient httpClient = HttpClients.custom().setSSLSocketFactory(sslsf).build();
        CloseableHttpResponse response = null;
        String resultString = "";
        try {
            log.debug("-->>Http POST请求地址："+url);
            log.debug("-->>Http 请求参数："+json);
            // 创建Http Post请求
            HttpPost httpPost = new HttpPost(url);
            httpPost.setConfig(requestConfig);
            // 创建请求内容
            StringEntity entity = new StringEntity(json, ContentType.APPLICATION_JSON);
            httpPost.setEntity(entity);

            for (Map.Entry<String, String> entry : headers.entrySet()) {
                httpPost.addHeader(entry.getKey(),entry.getValue());

            }

            // 执行http请求
            response = httpClient.execute(httpPost);
            // 判断返回状态是否为200
            if (response.getStatusLine().getStatusCode() == 200) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
            }
            else if (response.getStatusLine().getStatusCode() == 404) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
                JSONArray ar404 = JSONArray.parseArray(resultString);
                JSONObject ob404 = (JSONObject) ar404.get(0);
                String message = ob404.getString("message");
                if(StringUtils.isNotBlank(message) && "No product found for this date".equals(message)){
                    return null;
                }
                else {
                    log.error("Http 响应状态码："+response.getStatusLine().getStatusCode());
                    throw new HttpClientException("错误内容是：", EntityUtils.toString(response.getEntity(), "UTF-8"));
                }
            }
            else{
                log.error("Http 响应状态码："+response.getStatusLine().getStatusCode());
                throw new HttpClientException("错误内容是：", EntityUtils.toString(response.getEntity(), "UTF-8"));
            }
        } catch (Exception e) {
            log.error("Http 发送请求异常 url:{}",url,e);
            throw new HttpClientException("发送请求失败! {}",HttpClientException.getErrorContent(e));
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
                httpClient.close();
            } catch (IOException e) {
                log.error("Http 关闭流异常",e);
            }
        }
        return JSONObject.parseObject(resultString);
    }

    /**
     * 发送post请求，接收json响应数据
     *  POST application/json
     * @param url 请求地址
     * @param json json入参
     * @return
     */
    public static JSONArray doPostJsonArr(String url, String json,Map<String,String> headers) throws HttpClientException {
        if(StringUtils.isBlank(json)){
            log.error("-->>Http POST发送json数据，json不能为空，url:"+url);
            return null;
        }
//        HttpHost proxy = new HttpHost("127.0.0.1", 7890);
//        RequestConfig requestPostConfig = RequestConfig.custom()
//                .setProxy(proxy)
//                .setConnectTimeout(3600000)
//                .setSocketTimeout(3600000)
//                .setConnectionRequestTimeout(3000)
//                .build();

//        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpClient httpClient = HttpClients.custom().setSSLSocketFactory(sslsf).build();
        CloseableHttpResponse response = null;
        String resultString = "";
        try {
            log.debug("-->>Http POST请求地址："+url);
            log.debug("-->>Http 请求参数："+json);
            // 创建Http Post请求
            HttpPost httpPost = new HttpPost(url);
            httpPost.setConfig(requestConfig);
            // 创建请求内容
            StringEntity entity = new StringEntity(json, ContentType.APPLICATION_JSON);
            httpPost.setEntity(entity);

            for (Map.Entry<String, String> entry : headers.entrySet()) {
                httpPost.addHeader(entry.getKey(),entry.getValue());

            }

            // 执行http请求
            response = httpClient.execute(httpPost);
            // 判断返回状态是否为200
            if (response.getStatusLine().getStatusCode() == 200) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
                log.info("=====Http 响应内容正常=====");
                log.debug("Http 响应内容："+ resultString);
            }else{
                log.error("Http 响应状态码："+response.getStatusLine().getStatusCode());
                throw new HttpClientException("请求失败 状态码：{}",response.getStatusLine().getStatusCode());
            }
        } catch (Exception e) {
            log.error("Http 发送请求异常 url:{}",url,e);
            log.error("结果是==" + e.getMessage());
            throw new HttpClientException("发送请求失败 url:{}",url);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
                httpClient.close();
            } catch (IOException e) {
                log.error("Http 关闭流异常",e);
            }
        }
        return JSONObject.parseArray(resultString);
    }
	 /**
     * 发送get请求，接收json响应数据 [使用代理]
     *
     * @param url 访问地址，不拼接
     * @param params query参数
     * @param headers 请求头
     * @param proxyHost 代理服务器地址
     * @param proxyPort 代理服务器端口
     * @param proxyUser 认证用户名
     * @param proxyPassword 认证密码
     * @return
     * @throws HttpClientException
     */
    public static JSONObject doGetProxy(String url,
                                        Map<String, String > params,
                                        Map<String, String > headers,
                                        String proxyHost,Integer proxyPort,
                                        String proxyUser , String proxyPassword) throws HttpClientException{
        String resultString = "";
        CloseableHttpResponse response = null;
        CloseableHttpClient httpClient = null;
        try {
            // 设置代理HttpHost
            HttpHost proxy = new HttpHost(proxyHost, proxyPort);

            // 设置代理认证
            CredentialsProvider provider = new BasicCredentialsProvider();
            provider.setCredentials(new AuthScope(proxy), new UsernamePasswordCredentials(proxyUser, proxyPassword));

            httpClient = HttpClients.custom().setDefaultCredentialsProvider(provider).build();

            // 构建URI
            URIBuilder builder = new URIBuilder(url);
            if (params != null) {
                for (String key : params.keySet()) {
                    builder.addParameter(key, params.get(key));
                }
            }
            URI uri = builder.build();

            // 装配发送Get请求
            HttpGet httpGet = new HttpGet(uri);
            log.info("-->> ProxyHttp 请求内容："+uri.toString());

            // 请求设置时间
            RequestConfig requestConfig = RequestConfig.custom()
                    .setProxy(proxy)
                    .setConnectTimeout(10000)
                    .setSocketTimeout(10000)
                    .setConnectionRequestTimeout(3000)
                    .build();
            httpGet.setConfig(requestConfig);

            // 装配请求头
            if (null != headers){
                for(Map.Entry<String, String> entry : headers.entrySet()) {
                    httpGet.setHeader(entry.getKey(), entry.getValue());
                }
            }

            // 执行请求
            response = httpClient.execute(httpGet);

            // 判断返回状态是否为200
            if (response.getStatusLine().getStatusCode() == 200) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
                log.info("ProxyHttp 响应内容："+resultString);
            }else{
                log.error("ProxyHttp 响应状态码："+response.getStatusLine().getStatusCode());
                throw new HttpClientException("请求失败");
            }
        } catch (IOException | URISyntaxException e) {
            log.error("ProxyHttp 发送请求异常",e);
            throw new HttpClientException("ProxyHttp 发送请求失败 url:{}",url);
        }  finally {
            try {
                if (response != null) {
                    response.close();
                }
                httpClient.close();
            } catch (IOException e) {
                log.error("ProxyHttp 关闭流异常",e);
            }
        }
        return JSONObject.parseObject(resultString);
    }

    /**
     * 发送post请求，form-data数据传输
     * POST multipart/form-data
     * @param url 请求地址
     * @return 返回String数据
     */
    public static String doPostFormData(String url,Map<String, String> formData,String ip,Integer port) throws HttpClientException{
        HttpHost proxy = new HttpHost(ip, port);
        requestConfig = RequestConfig.custom()
                .setProxy(proxy)
                .setConnectTimeout(30000)
                .setSocketTimeout(30000)
                .setConnectionRequestTimeout(30000)
                .setCookieSpec(CookieSpecs.STANDARD)//避免返回的cookiee无效
                .build();
        // 创建Httpclient对象
        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpResponse response = null;
        String resultString = "";
        try {
            // 创建Http Post请求
            log.debug("-->>Http POST请求地址："+url);

            HttpPost httpPost = new HttpPost(url);
            httpPost.setConfig(requestConfig);
            // 创建参数列表
//            httpPost.setHeader("Content-Type", "multipart/form-data;charset=utf-8"); // 报错
            MultipartEntityBuilder multipartEntityBuilder = MultipartEntityBuilder.create();
            if (formData != null) {
                log.debug("-->>Http POST form-data内容："+ JSON.toJSONString(formData));
                for (String key : formData.keySet()) {
                    multipartEntityBuilder.addTextBody(key,formData.get(key), ContentType.MULTIPART_FORM_DATA);
                }
            }

            httpPost.setEntity(multipartEntityBuilder.build());
            // 执行http请求
            response = httpClient.execute(httpPost);
            // 判断返回状态是否为200
            if (response.getStatusLine().getStatusCode() == 200) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
            }else{
                log.error("Http 响应状态码："+response.getStatusLine().getStatusCode());
                throw new HttpClientException("请求失败 状态码：{}",response.getStatusLine().getStatusCode());
            }
        } catch (Exception e) {
            log.error("Http 发送请求异常",e);
            throw new HttpClientException("发送请求失败 url:{}",url);
        } finally {
            try {
                response.close();
            } catch (IOException e) {
                log.error("Http 关闭流异常",e);
            }
        }
        return resultString;
    }

    /**
     * 发送post请求并重定向到get请求，form-data数据传输
     * POST multipart/form-data
     * @param url 请求地址
     * @return 返回String数据
     */
    public static String doPostFormDataReToGet(String url, Map<String, String> formData, String ip, Integer port,String mainUrl) throws HttpClientException {
        HttpHost proxy = new HttpHost(ip, port);
        requestConfig = RequestConfig.custom()
                .setProxy(proxy)
                .setConnectTimeout(30000)
                .setSocketTimeout(30000)
                .setConnectionRequestTimeout(30000)
                .setCookieSpec(CookieSpecs.STANDARD)
                .build();

        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpResponse response = null;
        String resultString = "";

        try {
            log.debug("-->>Http POST请求地址：" + url);

            HttpPost httpPost = new HttpPost(url);
            httpPost.setConfig(requestConfig);

            // 创建参数列表
            MultipartEntityBuilder multipartEntityBuilder = MultipartEntityBuilder.create();
            if (formData != null) {
                log.debug("-->>Http POST form-data内容：" + JSON.toJSONString(formData));
                for (String key : formData.keySet()) {
                    multipartEntityBuilder.addTextBody(key, formData.get(key), ContentType.MULTIPART_FORM_DATA);
                }
            }

            httpPost.setEntity(multipartEntityBuilder.build());

            // 执行http请求
            response = httpClient.execute(httpPost);
            int statusCode = response.getStatusLine().getStatusCode();

            // 判断返回状态是否为200或重定向
            if (statusCode == 200) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
            } else if (statusCode == 301 || statusCode == 302) {
                String redirectUrl = response.getFirstHeader("Location").getValue();
                log.debug("Redirecting to: " + redirectUrl);

                // 使用GET请求进行重定向
                redirectUrl = mainUrl + redirectUrl;
                HttpGet redirectGet = new HttpGet(redirectUrl);
                redirectGet.setConfig(requestConfig);

                // 执行重定向请求
                response = httpClient.execute(redirectGet);
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
            } else {
                log.error("Http 响应状态码：" + statusCode);
                throw new HttpClientException("请求失败 状态码：{}", statusCode);
            }
        } catch (Exception e) {
            log.error("Http 发送请求异常", e);
            throw new HttpClientException("发送请求失败 url:{}", url);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                log.error("Http 关闭流异常", e);
            }
        }

        return resultString;
    }

    /**
     * 发送post请求，form-data数据传输
     * POST multipart/form-data
     * @param url 请求地址
     * @return 返回String数据
     */
    public static JSONObject doPostFormDataJson(String url,Map<String, String> formData,String ip,Integer port) throws HttpClientException{
        HttpHost proxy = new HttpHost(ip, port);
        requestConfig = RequestConfig.custom()
                .setProxy(proxy)
                .setConnectTimeout(30000)
                .setSocketTimeout(30000)
                .setConnectionRequestTimeout(30000)
                .setCookieSpec(CookieSpecs.STANDARD)//避免返回的cookiee无效
                .build();
        // 创建Httpclient对象
        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpResponse response = null;
        String resultString = "";
        try {
            // 创建Http Post请求
            log.debug("-->>Http POST请求地址："+url);

            HttpPost httpPost = new HttpPost(url);
            httpPost.setConfig(requestConfig);
            // 创建参数列表
//            httpPost.setHeader("Content-Type", "multipart/form-data;charset=utf-8"); // 报错
            MultipartEntityBuilder multipartEntityBuilder = MultipartEntityBuilder.create();
            if (formData != null) {
                log.debug("-->>Http POST form-data内容："+ JSON.toJSONString(formData));
                for (String key : formData.keySet()) {
                    multipartEntityBuilder.addTextBody(key,formData.get(key), ContentType.MULTIPART_FORM_DATA);
                }
            }

            httpPost.setEntity(multipartEntityBuilder.build());
            // 执行http请求
            response = httpClient.execute(httpPost);
            // 判断返回状态是否为200
            if (response.getStatusLine().getStatusCode() == 200) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
            }else{
                log.error("Http 响应状态码："+response.getStatusLine().getStatusCode());
                throw new HttpClientException("请求失败 状态码：{}",response.getStatusLine().getStatusCode());
            }
        } catch (Exception e) {
            log.error("Http 发送请求异常",e);
            throw new HttpClientException("发送请求失败 url:{}",url);
        } finally {
            try {
                response.close();
            } catch (IOException e) {
                log.error("Http 关闭流异常",e);
            }
        }
        return JSONObject.parseObject(resultString);
    }

    /**
     * 发送post请求，form-data数据传输
     * POST multipart/form-data
     * @param url 请求地址
     * @return 返回String数据
     */
    public static String doPostFormData(String url,Map<String, String> formData,Map<String,String> headers, String ip,Integer port) throws HttpClientException{
        HttpHost proxy = new HttpHost(ip, port);
        requestConfig = RequestConfig.custom()
                .setProxy(proxy)
                .setConnectTimeout(30000)
                .setSocketTimeout(30000)
                .setConnectionRequestTimeout(30000)
                .setCookieSpec(CookieSpecs.STANDARD)//避免返回的cookiee无效
                .build();
        // 创建Httpclient对象
        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpResponse response = null;
        String resultString = "";
        try {
            // 创建Http Post请求
            log.debug("-->>Http POST请求地址："+url);

            HttpPost httpPost = new HttpPost(url);
            httpPost.setConfig(requestConfig);
            // 创建参数列表
//            httpPost.setHeader("Content-Type", "multipart/form-data;charset=utf-8"); // 报错
            if(headers != null){
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    httpPost.addHeader(entry.getKey(),entry.getValue());

                }
            }

            MultipartEntityBuilder multipartEntityBuilder = MultipartEntityBuilder.create();
            if (formData != null) {
//                log.info("-->>Http POST form-data内容："+ JSON.toJSONString(formData));
                for (String key : formData.keySet()) {
                    multipartEntityBuilder.addTextBody(key,formData.get(key), ContentType.MULTIPART_FORM_DATA);
                }
            }

            httpPost.setEntity(multipartEntityBuilder.build());

            // 执行http请求
            response = httpClient.execute(httpPost);
            // 判断返回状态是否为200
            if (response.getStatusLine().getStatusCode() == 200) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
            }else{
                log.error("Http 响应状态码："+response.getStatusLine().getStatusCode());
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
                throw new HttpClientException("请求失败 状态码：{}",response.getStatusLine().getStatusCode());
            }
        } catch (Exception e) {
            log.error("Http 发送请求异常",e);
            throw new HttpClientException("发送请求失败 url:{}",url);
        } finally {
            try {
                response.close();
            } catch (IOException e) {
                log.error("Http 关闭流异常",e);
            }
        }
        return resultString;
    }

    /**
     * 发送post请求，form-data数据传输
     * POST multipart/form-data
     * @param url 请求地址
     * @return 返回String数据
     */
    public static JSONObject doPostFormDataJson(String url,Map<String, String> formData,Map<String,String> headers, String ip,Integer port) throws HttpClientException{
        HttpHost proxy = new HttpHost(ip, port);
        requestConfig = RequestConfig.custom()
                .setProxy(proxy)
                .setConnectTimeout(30000)
                .setSocketTimeout(30000)
                .setConnectionRequestTimeout(30000)
                .setCookieSpec(CookieSpecs.STANDARD)//避免返回的cookiee无效
                .build();
        // 创建Httpclient对象
        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpResponse response = null;
        String resultString = "";
        try {
            // 创建Http Post请求
            log.debug("-->>Http POST请求地址："+url);

            HttpPost httpPost = new HttpPost(url);
            httpPost.setConfig(requestConfig);
            // 创建参数列表
//            httpPost.setHeader("Content-Type", "multipart/form-data;charset=utf-8"); // 报错
            if(headers != null){
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    httpPost.addHeader(entry.getKey(),entry.getValue());

                }
            }

            MultipartEntityBuilder multipartEntityBuilder = MultipartEntityBuilder.create();
            if (formData != null) {
//                log.info("-->>Http POST form-data内容："+ JSON.toJSONString(formData));
                for (String key : formData.keySet()) {
                    multipartEntityBuilder.addTextBody(key,formData.get(key), ContentType.MULTIPART_FORM_DATA);
                }
            }

            httpPost.setEntity(multipartEntityBuilder.build());

            // 执行http请求
            response = httpClient.execute(httpPost);
            // 判断返回状态是否为200
            if (response.getStatusLine().getStatusCode() == 200) {
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
            }else{
                log.error("Http 响应状态码："+response.getStatusLine().getStatusCode());
                resultString = EntityUtils.toString(response.getEntity(), "UTF-8");
                throw new HttpClientException("请求失败 状态码：{}",response.getStatusLine().getStatusCode());
            }
        } catch (Exception e) {
            log.error("Http 发送请求异常",e);
            throw new HttpClientException("发送请求失败 url:{}",url);
        } finally {
            try {
                response.close();
            } catch (IOException e) {
                log.error("Http 关闭流异常",e);
            }
        }
        return JSONObject.parseObject(resultString);
    }
}