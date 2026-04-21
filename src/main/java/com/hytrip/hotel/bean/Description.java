package com.hytrip.hotel.bean;

import com.alibaba.fastjson.annotation.JSONField;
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
 * 目的地信息
 * </p>
 *
 * @author suzhonghui
 * @since 2025-07-25
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("description")
@Schema(name = "Description对象", description = "目的地信息")
public class Description implements Serializable {

    private static final long serialVersionUID=1L;

    @Schema(name = "cityName",description = "城市名称")
    @JSONField(name = "city_name")
    @TableField("city_name")
    private String cityName;

    @Schema(name = "code",description = "城市编号")
    @TableField("code")
    private String code;

    @Schema(name = "localeName",description = "国家或地区名称")
    @JSONField(name = "locale_name")
    @TableField("locale_name")
    private String localeName;

    @Schema(name = "countryCode",description = "国家编号")
    @JSONField(name = "country_code")
    @TableField("country_code")
    private String countryCode;

    @Schema(name = "stateCode",description = "州代码")
    @JSONField(name = "state_code")
    @TableField("state_code")
    private String stateCode;

    @Schema(name = "type",description = "目的地类型“city,region,etc”")
    @TableField("type")
    private String type;

    @Schema(name = "language",description = "响应的语言")
    @TableField("language")
    private String language;


}
