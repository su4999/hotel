package com.hytrip.hotel.bean;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 酒店信息
 * </p>
 *
 * @author suzhonghui
 * @since 2025-07-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("hotel")
@Schema(name = "Hotel对象", description = "酒店信息")
public class Hotel implements Serializable {

    private static final long serialVersionUID=1L;

    @Schema(name = "code",description = "酒店编号")
    @TableField("code")
    private String code;

    @Schema(name = "address",description = "酒店地址")
    @TableField("address")
    private String address;

    @Schema(name = "chainName",description = "酒店连锁名称")
    @JSONField(name = "chain_name")
    @TableField("chain_name")
    private String chainName;

    @Schema(name = "cityName",description = "酒店所在城市")
    @JSONField(name = "city_name")
    @TableField("city_name")
    private String cityName;

    @Schema(name = "hotelName",description = "酒店名称")
    @JSONField(name = "hotel_name")
    @TableField("hotel_name")
    private String hotelName;

    @Schema(name = "latitude",description = "纬度")
    @TableField("latitude")
    private String latitude;

    @Schema(name = "longitude",description = "经度")
    @TableField("longitude")
    private String longitude;

    @Schema(name = "localeName",description = "酒店所在区域或地方名称")
    @JSONField(name = "locale_name")
    @TableField("locale_name")
    private String localeName;

    @Schema(name = "postalCode",description = "酒店所在地邮政编码")
    @JSONField(name = "postal_code")
    @TableField("postal_code")
    private String postalCode;

    @Schema(name = "starRating",description = "酒店星级")
    @JSONField(name = "star_rating")
    @TableField("star_rating")
    private String starRating;

    @Schema(name = "stateCode",description = "酒店所属地区编号")
    @JSONField(name = "state_code")
    @TableField("state_code")
    private String stateCode;

    @Schema(name = "image",description = "主图片URL")
    @TableField("image")
    private String image;

    @Schema(name = "countryName",description = "所属国家")
    @JSONField(name = "country_name")
    @TableField("country_name")
    private String countryName;

    @Schema(name = "countryCode",description = "所属国家编号")
    @JSONField(name = "country_code")
    @TableField("country_code")
    private String countryCode;

    @Schema(name = "cityCode",description = "城市编号")
    @JSONField(name = "city_code")
    @TableField("city_code")
    private String cityCode;
}
