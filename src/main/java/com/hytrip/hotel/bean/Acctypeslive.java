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
@TableName("acctypeslive")
@Schema(name = "Acctypeslive对象", description = "")
public class Acctypeslive implements Serializable {

    private static final long serialVersionUID=1L;

    @Schema(name = "RoomCode",description = "房型编号")
    @TableField("RoomCode")
    private String RoomCode;

    @Schema(name = "RoomDesc",description = "房型表述")
    @TableField("RoomDesc")
    private String RoomDesc;

    @Schema(name = "RoomPax",description = "最大容纳人数")
    @TableField("RoomPax")
    private Integer RoomPax;

    @Schema(name = "RoomExtraBed",description = "是否允许携带一个小孩")
    @TableField("RoomExtraBed")
    private Integer RoomExtraBed;


}
