package com.hytrip.hotel.bean;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 供应商接口日志表
 * </p>
 *
 * @author suzhonghui
 * @since 2024-07-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("log_info_hotel")
@Schema(name = "LogInfoHotel对象", description = "供应商接口日志表")
public class LogInfoHotel implements Serializable {

    private static final long serialVersionUID=1L;

    @Schema(name = "triggerTime",description = "触发时间")
    @TableField("trigger_time")
    private LocalDateTime triggerTime;

    @Schema(name = "hotelSupplier",description = "酒店供应商")
    @TableField("hotel_supplier")
    private String hotelSupplier;

    @Schema(name = "fromUrl",description = "发起方的接口地址")
    @TableField("from_url")
    private String fromUrl;

    @Schema(name = "fromHttpMethod",description = "发起方HTTP 方法")
    @TableField("from_http_method")
    private String fromHttpMethod;

    @Schema(name = "fromRequestBody",description = "发起方请求参数内容")
    @TableField("from_request_body")
    private String fromRequestBody;

    @Schema(name = "fromResponseBody",description = "发起方响应体内容")
    @TableField("from_response_body")
    private String fromResponseBody;

    @Schema(name = "fromExceptionStackTrace",description = "发起方异常堆栈信息")
    @TableField("from_exception_stack_trace")
    private String fromExceptionStackTrace;

    @Schema(name = "supplierUrl",description = "供应商接口地址")
    @TableField("supplier_url")
    private String supplierUrl;

    @Schema(name = "supplierHttpMethod",description = "供应商HTTP 方法")
    @TableField("supplier_http_method")
    private String supplierHttpMethod;

    @Schema(name = "supplierRequestBody",description = "供应商请求参数内容")
    @TableField("supplier_request_body")
    private String supplierRequestBody;

    @Schema(name = "supplierResponseBody",description = "供应商响应体内容")
    @TableField("supplier_response_body")
    private String supplierResponseBody;

    @Schema(name = "supplierExceptionStackTrace",description = "供应商异常堆栈信息")
    @TableField("supplier_exception_stack_trace")
    private String supplierExceptionStackTrace;

    @Schema(name = "toDuration",description = "请求供应商接口响应时间间隔（单位秒）")
    @TableField("to_duration")
    private Double toDuration;

    @Schema(name = "logType",description = "日志级别（DEBUG、INFO、ERROR）")
    @TableField("log_type")
    private String logType;

    @Schema(name = "appName",description = "渠道账号")
    @TableField("app_name")
    private String appName;

    @Schema(name = "supplierOrderId",description = "供应商单号")
    @TableField("supplier_order_id")
    private String supplierOrderId;


}
