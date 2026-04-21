package com.hytrip.hotel.util;

import cn.hutool.core.util.StrUtil;
import com.heytrip.common.utils.MD5Utils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.Instant;

/**
 * @Author: zhong
 * @CreateTime: 2024-07-26  09:31
 * @Description: TODO 鉴权工具类
 * @Version: 1.0
 */
@Slf4j
public class LoginUtil {

    /**
     * 判断请求是否合法
     * @param request
     * @return
     */
    public static Boolean isLegal(HttpServletRequest request,String orApp,String secret){

        boolean isLegal = false;
        String sign = request.getHeader("sign");
        String naApp = request.getHeader("app");
        String timestamp = request.getHeader("timestamp");
        if(StringUtils.isNoneEmpty(sign) && StringUtils.isNoneEmpty(naApp) && StringUtils.isNoneEmpty(timestamp)){
            String [] orAppAr = orApp.split(",");
            String [] orSecretAr = secret.split(",");
            for(int n = 0; n < orAppAr.length; n++){
                String nowSign = orAppAr[n];
                if(nowSign.equals(naApp)){
                    String reSignOg = "app"+ naApp +"secret"+ orSecretAr[n] +"timestamp" + timestamp;
                    String reSign = MD5Utils.string2MD5(reSignOg);
                    return reSign.equals(sign);
                }
            }
        }
        return isLegal;
    }

    public static void main(String[] args) {
        Instant instant = Instant.now();
        long timestampSeconds = instant.getEpochSecond();
        log.info("时间是==" + timestampSeconds);
        String r = "appxw_zhong@DBI1122secretA43GQeaqM$@8pA@wgM8kCSF^RWse^#5Gtimestamp{}";
        r = StrUtil.format(r,timestampSeconds);
        String reSign = MD5Utils.string2MD5(r);
        log.info("签名是=" + reSign);
    }
    /**
     * 判断请求sign是否过期
     * @param request
     * @return
     */
    public static Boolean isTimeOut(HttpServletRequest request){
//        log.info("请求地址是" + request.getRequestURL());
        Instant instant = Instant.now();
        long timestampSeconds = instant.getEpochSecond();
//        log.info("当前时间是" + timestampSeconds);
        boolean isLegal = true;
        String timestamp = request.getHeader("timestamp");
//        log.info("传入时间是" + timestamp);
        if(StringUtils.isNoneEmpty(timestamp)){
            long timestampL = Long.parseLong(timestamp);
//            log.info("转换后的时间是" + timestampL);
            if((timestampSeconds - timestampL) <= 600 ){
                isLegal = false;
//                log.info("时间范围内，允许请求");
            }
        }
        return isLegal;
    }

//    public static void main(String[] args) {
//        Instant instant = Instant.now();
//        long timestampSeconds = instant.getEpochSecond();
//        log.info("时间是=" + timestampSeconds);
//        String reSignOg = "apphy_zhong_321secrethy_123456timestamp" + timestampSeconds;
//        String reSign = MD5Utils.string2MD5(reSignOg);
//        log.info(reSign);
//    }
}
