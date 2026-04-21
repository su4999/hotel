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
@TableName("hotelroomslive")
@Schema(name = "Hotelroomslive对象", description = "")
public class Hotelroomslive implements Serializable {

    private static final long serialVersionUID=1L;

    @Schema(name = "HotelCode",description = "酒店编号")
    @TableField("HotelCode")
    private String HotelCode;

    @Schema(name = "RoomCode",description = "房型编号")
    @TableField("RoomCode")
    private String RoomCode;


}
