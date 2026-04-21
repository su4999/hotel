package com.hytrip.hotel.util;

import java.io.PrintWriter;
import java.io.StringWriter;

public class HttpClientException extends RuntimeException{

    public HttpClientException() {
        super();
    }

    public HttpClientException(String message, Throwable cause) {
        super(message, cause);
    }

    public HttpClientException(String message) {
        super(message);
    }

    public HttpClientException(String message, Object... objects) {
        super(convertMessage(message,objects));
    }

    public HttpClientException(Throwable cause) {
        super(cause);
    }

    public static String convertMessage(String message,Object... objects) {
        if (message.indexOf("{}")>0){
            String s = message.replaceAll("\\{\\}", "%s");
            String format = null;
            try {
                format = String.format(s, objects);
            } catch (Exception e) {
                return message;
            }
            return format;
        }else {
            return message;
        }
    }

    public static String getErrorContent(Exception e){
        // 创建一个 StringWriter 和 PrintWriter 对象来捕获异常信息
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);

        // 将异常堆栈信息输出到 PrintWriter
        e.printStackTrace(pw);

        // 获取整个异常信息的字符串形式
        return sw.toString();
    }
}