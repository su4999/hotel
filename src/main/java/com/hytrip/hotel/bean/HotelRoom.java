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
 * 基础房型信息
 * </p>
 *
 * @author suzhonghui
 * @since 2025-07-28
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("hotel_room")
@Schema(name = "HotelRoom对象", description = "基础房型信息")
public class HotelRoom implements Serializable {

    private static final long serialVersionUID=1L;

    @Schema(name = "hotelCode",description = "酒店编号")
    @TableField("hotel_code")
    private String hotelCode;

    @Schema(name = "hotelName",description = "酒店名称")
    @TableField("hotel_name")
    private String hotelName;

    @Schema(name = "roomId",description = "房型编号")
    @TableField("room_id")
    private String roomId;

    @Schema(name = "roomName",description = "房型名称")
    @TableField("room_name")
    private String roomName;

    @Schema(name = "ratePlanId",description = "价格计划编号")
    @TableField("rate_plan_id")
    private String ratePlanId;

    @Schema(name = "ratePlanName",description = "价格计划详情")
    @TableField("rate_plan_name")
    private String ratePlanName;

    @Schema(name = "bedTypeDesc",description = "床型描述")
    @TableField("bed_type_desc")
    private String bedTypeDesc;


}
