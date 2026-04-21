package com.hytrip.hotel.bean;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 
 * </p>
 *
 * @author suzhonghui
 * @since 2024-07-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("nationalityrestrictions")
@Schema(name = "Nationalityrestrictions对象", description = "")
public class Nationalityrestrictions implements Serializable {

    private static final long serialVersionUID=1L;

    @Schema(name = "countryName",description = "国家名称")
    @TableField("country_name")
    private String countryName;

    @Schema(name = "countryCode",description = "国家编号")
    @TableField("country_code")
    private String countryCode;

    @Schema(name = "cityName",description = "城市名称")
    @TableField("city_name")
    private String cityName;

    @Schema(name = "cityCode",description = "城市编号")
    @TableField("city_code")
    private String cityCode;

    @Schema(name = "hotelCode",description = "酒店编号")
    @TableField("hotel_code")
    private String hotelCode;

    @Schema(name = "hotelName",description = "酒店名称")
    @TableField("hotel_name")
    private String hotelName;

    @Schema(name = "mainHotelCode",description = "主酒店编号")
    @TableField("main_hotel_code")
    private String mainHotelCode;

    @Schema(name = "from",description = "执行时间")
    @TableField("from")
    private String from;

    @Schema(name = "to",description = "执行结束时间")
    @TableField("to")
    private String to;

    @Schema(name = "paxCountry",description = "执行国家")
    @TableField("pax_country")
    private String paxCountry;

    @Schema(name = "paxCountryCode",description = "执行国家代码")
    @TableField("pax_country_code")
    private String paxCountryCode;

    @Schema(name = "type",description = "类型")
    @TableField("type")
    private String type;


}
