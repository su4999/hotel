package com.hytrip.hotel.bean;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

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
@TableName("hotel_toc")
@Schema(name = "HotelToC对象", description = "ToC酒店信息")
public class HotelToC implements Serializable {

    private static final long serialVersionUID=1L;
    @Schema(name = "HotelCode",description = "酒店编号")
    @TableField("HotelCode")
    private String HotelCode;

    @Schema(name = "HotelName",description = "酒店名称")
    @TableField("HotelName")
    private String HotelName;

    @Schema(name = "Address",description = "酒店地址")
    @TableField("Address")
    private String Address;

    @Schema(name = "PostCode",description = "邮政编码")
    @TableField("PostCode")
    private String PostCode;

    @Schema(name = "CityCode",description = "城市编号")
    @TableField("CityCode")
    private String CityCode;

    @Schema(name = "CityName",description = "城市名称")
    @TableField("CityName")
    private String CityName;

    @Schema(name = "CountryCode",description = "国家编号")
    @TableField("CountryCode")
    private String CountryCode;

    @Schema(name = "CountryName",description = "国家名称")
    @TableField("CountryName")
    private String CountryName;

    @Schema(name = "CityAreaCode",description = "城市区域编号")
    @TableField("CityAreaCode")
    private String CityAreaCode;

    @Schema(name = "CityAreaName",description = "城市区域名称")
    @TableField("CityAreaName")
    private String CityAreaName;

    @Schema(name = "LocationCode",description = "位置编号")
    @TableField("LocationCode")
    private String LocationCode;

    @Schema(name = "LocationName",description = "位置名称")
    @TableField("LocationName")
    private String LocationName;

    @Schema(name = "Longitude",description = "经度")
    @TableField("Longitude")
    private String Longitude;

    @Schema(name = "Latitude",description = "维度")
    @TableField("Latitude")
    private String Latitude;

    @Schema(name = "Telephone",description = "电话")
    @TableField("Telephone")
    private String Telephone;

    @Schema(name = "Fax",description = "fax")
    @TableField("Fax")
    private String Fax;

    @Schema(name = "Email",description = "邮件")
    @TableField("Email")
    private String Email;

    @Schema(name = "Website",description = "网站地址")
    @TableField("Website")
    private String Website;

    @Schema(name = "StarRatingCode",description = "星级编号")
    @TableField("StarRatingCode")
    private String StarRatingCode;

    @Schema(name = "StarRatingName",description = "星级")
    @TableField("StarRatingName")
    private String StarRatingName;

    @Schema(name = "NearestStation",description = "最近的车站")
    @TableField("NearestStation")
    private String NearestStation;

    @Schema(name = "NoOfDisabledRooms",description = "残疾人房间数量")
    @TableField("NoOfDisabledRooms")
    private String NoOfDisabledRooms;

    @Schema(name = "NoOfFloors",description = "楼层数")
    @TableField("NoOfFloors")
    private String NoOfFloors;

    @Schema(name = "NoOfRooms",description = "房间数")
    @TableField("NoOfRooms")
    private String NoOfRooms;

    @TableField("CheckInTime")
    private String CheckInTime;

    @TableField("CheckOutTime")
    private String CheckOutTime;


}
