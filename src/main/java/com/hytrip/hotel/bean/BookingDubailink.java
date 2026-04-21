package com.hytrip.hotel.bean;

import java.math.BigDecimal;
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
 * 订单表-Dubailink
 * </p>
 *
 * @author zhong
 * @since 2024-08-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("booking_dubailink")
@Schema(name = "BookingDubailink对象", description = "订单表-Dubailink")
public class BookingDubailink implements Serializable {

    private static final long serialVersionUID=1L;

    @Schema(name = "createTime",description = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    @Schema(name = "searchHashKey",description = "创建订单的唯一值")
    @TableField("search_hash_key")
    private String searchHashKey;

    @Schema(name = "supplierOrderId",description = "供应商单号")
    @TableField("supplier_order_id")
    private String supplierOrderId;

    @Schema(name = "totalPrice",description = "渠道总卖价")
    @TableField("total_price")
    private BigDecimal totalPrice;

    @Schema(name = "totalBasePrice",description = "travco总底价")
    @TableField("total_base_price")
    private BigDecimal totalBasePrice;

    @Schema(name = "cancelTime",description = "取消订单截止时间")
    @TableField("cancel_time")
    private LocalDateTime cancelTime;

    @Schema(name = "cancelPrice",description = "取消金额")
    @TableField("cancel_price")
    private BigDecimal cancelPrice;

    @Schema(name = "currency",description = "币种")
    @TableField("currency")
    private String currency;

    @Schema(name = "bookStatus",description = "订单状态")
    @TableField("book_status")
    private String bookStatus;

    @Schema(name = "apiInput",description = "入参")
    @TableField("api_input")
    private String apiInput;

    @Schema(name = "apiOutput",description = "出参")
    @TableField("api_output")
    private String apiOutput;

    @Schema(name = "distributorOrderId",description = "分销商订单号")
    @TableField("distributor_order_id")
    private String distributorOrderId;

    @Schema(name = "appName",description = "渠道账号")
    @TableField("app_name")
    private String appName;

    @Schema(name = "hotelCode",description = "酒店编号")
    @TableField("hotel_code")
    private String hotelCode;

    @Schema(name = "roomName",description = "房型名称")
    @TableField("room_name")
    private String roomName;

    @Schema(name = "rateName",description = "价格计划名称")
    @TableField("rate_name")
    private String rateName;

}
