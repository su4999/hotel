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
 * @since 2024-08-06
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("hotelrateplans")
@Schema(name = "Hotelrateplans对象", description = "")
public class Hotelrateplans implements Serializable {

    private static final long serialVersionUID=1L;

    @Schema(name = "HotelCode",description = "酒店编号")
    @TableField("HotelCode")
    private String HotelCode;

    @Schema(name = "HotelName",description = "酒店名称")
    @TableField("HotelName")
    private String HotelName;

    @TableField("SubHotelCode")
    private String SubHotelCode;

    @Schema(name = "RatePlanCode",description = "价格计划编号")
    @TableField("RatePlanCode")
    private String RatePlanCode;

    @Schema(name = "RatePlanName",description = "价格计划名称")
    @TableField("RatePlanName")
    private String RatePlanName;

    @TableField("RoomCategoryCode")
    private String RoomCategoryCode;

    @TableField("RoomCategoryName")
    private String RoomCategoryName;

    @TableField("BoardBasisCode")
    private String BoardBasisCode;

    @TableField("BoardBasisName")
    private String BoardBasisName;

    @TableField("OfferDetailsCode")
    private String OfferDetailsCode;

    @TableField("OfferDetailsName")
    private String OfferDetailsName;

    @TableField("HotelCategoryCode")
    private String HotelCategoryCode;

    @TableField("HotelCategoryName")
    private String HotelCategoryName;

    @TableField("RateValidity")
    private String RateValidity;

    @Schema(name = "HasNationalityRestrictions",description = "是否有国际限制")
    @TableField("HasNationalityRestrictions")
    private String HasNationalityRestrictions;

    @Schema(name = "HasResortFees",description = "是否需要直接支付酒店度假费用")
    @TableField("HasResortFees")
    private String HasResortFees;

    @Schema(name = "AllowsChildren",description = "是否允许带小孩")
    @TableField("AllowsChildren")
    private String AllowsChildren;


}
