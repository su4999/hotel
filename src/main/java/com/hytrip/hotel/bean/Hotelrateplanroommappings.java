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
@TableName("hotelrateplanroommappings")
@Schema(name = "Hotelrateplanroommappings对象", description = "")
public class Hotelrateplanroommappings implements Serializable {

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

    @Schema(name = "RatePlanDescription",description = "价格计划详情")
    @TableField("RatePlanDescription")
    private String RatePlanDescription;

    @TableField("RoomCategoryName")
    private String RoomCategoryName;

    @TableField("BoardBasisName")
    private String BoardBasisName;

    @TableField("OfferDetailsName")
    private String OfferDetailsName;

    @Schema(name = "RoomCode",description = "房型编号")
    @TableField("RoomCode")
    private String RoomCode;

    @Schema(name = "RoomName",description = "房型名称")
    @TableField("RoomName")
    private String RoomName;

    @Schema(name = "BedType",description = "床型")
    @TableField("BedType")
    private String BedType;


}
