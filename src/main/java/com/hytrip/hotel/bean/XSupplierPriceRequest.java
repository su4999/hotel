package com.hytrip.hotel.bean;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Author: zhong
 * @CreateTime: 2024-08-14  17:29
 * @Description: TODO
 * @Version: 1.0
 */
@Data
public class XSupplierPriceRequest implements Serializable {
    /**
     * 供应商类型（找colin定义）
     */
    @JsonProperty(value = "suppliertype")
    private String supplierType;

    @JsonProperty(value = "hotelid")
    private String hotelId;

    @JsonProperty(value = "hotelids")
    private String hotelIds;

    @JsonProperty(value = "checkindate")
    private String checkInDate;

    @JsonProperty(value = "checkoutdate")
    private String checkOutDate;

    @JsonProperty(value = "cache")
    private int cache = 1;

    @JsonProperty(value = "mode")
    private int mode = 1;

    @JsonProperty(value = "distributemode")
    private String distributeMode;

    @JsonProperty(value = "invoicetype")
    private String invoiceType;

    @JsonProperty(value = "occupancy")
    private String occupancy;

    @JsonProperty(value = "query")
    private String query;

    @JsonProperty(value = "language")
    private String language;

    @JsonProperty(value = "roomnum")
    private Integer roomNum;

    @JsonProperty(value = "currency")
    private String currency;

    @JsonProperty(value = "hourlyroom")
    private Integer hourlyRoom;

    @JsonProperty(value = "channel")
    private String channel;

    @JsonProperty(value = "channelcompany")
    private String channelCompany;

    @JsonProperty(value = "supplierorderid")
    private String supplierOrderId;

    @JsonProperty(value = "roomid")
    private String roomId;

    @JsonProperty(value = "rateplanid")
    private String ratePlanId;
}
