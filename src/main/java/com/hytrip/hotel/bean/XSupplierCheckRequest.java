package com.hytrip.hotel.bean;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Author: zhong
 * @CreateTime: 2024-08-21  17:19
 * @Description: TODO
 * @Version: 1.0
 */
@Data
public class XSupplierCheckRequest implements Serializable {
    private String roomId;
    private String ratePlanId;
    private BigDecimal totalPrice;
    private BigDecimal salePrice;
    private String shop;
    private String supplierType;
    private String hotelId;
    private String hotelIds;
    private String checkInDate;
    private String checkOutDate;
    private int cache = 1;
    private int mode = 1;
    private String distributeMode;
    private String invoiceType;
    private String occupancy;
    private String query;
    private String language;
    private Integer roomNum;
    private String currency;
    private Integer hourlyRoom;
    private String channel;
    private String channelCompany;
    private String supplierOrderId;
}
