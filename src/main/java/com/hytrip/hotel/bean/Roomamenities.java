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
 * 房型设施表
 * </p>
 *
 * @author suzhonghui
 * @since 2024-07-30
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("roomamenities")
@Schema(name = "Roomamenities对象", description = "房型设施表")
public class Roomamenities implements Serializable {

    private static final long serialVersionUID=1L;

    @Schema(name = "HotelCode",description = "酒店编号")
    @TableField("HotelCode")
    private String HotelCode;

    @Schema(name = "RoomAmenityCode",description = "房型设施编号")
    @TableField("RoomAmenityCode")
    private String RoomAmenityCode;

    @Schema(name = "RoomAmenityName",description = "房型设施名称")
    @TableField("RoomAmenityName")
    private String RoomAmenityName;


}
