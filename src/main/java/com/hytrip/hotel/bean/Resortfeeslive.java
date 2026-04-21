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
 * 酒店税费政策
 * </p>
 *
 * @author suzhonghui
 * @since 2024-07-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("resortfeeslive")
@Schema(name = "Resortfeeslive对象", description = "酒店税费政策")
public class Resortfeeslive implements Serializable {

    private static final long serialVersionUID=1L;

    @Schema(name = "HotelCode",description = "酒店编号")
    @TableField("HotelCode")
    private String HotelCode;

    @Schema(name = "HotelName",description = "酒店名称")
    @TableField("HotelName")
    private String HotelName;

    @Schema(name = "CityCode",description = "城市编号")
    @TableField("CityCode")
    private String CityCode;

    @Schema(name = "CityName",description = "城市名称")
    @TableField("CityName")
    private String CityName;

    @Schema(name = "CountryCode",description = "国家代码")
    @TableField("CountryCode")
    private String CountryCode;

    @Schema(name = "CountryName",description = "国家名称")
    @TableField("CountryName")
    private String CountryName;

    @Schema(name = "RatePerRoomPerNight",description = "每间房每晚的费率")
    @TableField("RatePerRoomPerNight")
    private String RatePerRoomPerNight;

    @Schema(name = "Notes",description = "注意事项")
    @TableField("Notes")
    private String Notes;

    @Schema(name = "Details",description = "详情")
    @TableField("Details")
    private String Details;

    @Schema(name = "Status",description = "状态")
    @TableField("Status")
    private String Status;

    @Schema(name = "HotelMasterCode",description = "酒店主编号")
    @TableField("HotelMasterCode")
    private String HotelMasterCode;


}
