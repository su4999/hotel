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
 * 酒店设施表
 * </p>
 *
 * @author suzhonghui
 * @since 2024-07-25
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("hotelamenities")
@Schema(name = "Hotelamenities对象", description = "酒店设施表")
public class Hotelamenities implements Serializable {

    private static final long serialVersionUID=1L;

    @Schema(name = "HotelCode",description = "酒店编号")
    @TableField("HotelCode")
    private String HotelCode;

    @Schema(name = "HotelAmenityCode",description = "酒店设施编号")
    @TableField("HotelAmenityCode")
    private String HotelAmenityCode;

    @Schema(name = "HotelAmenityName",description = "酒店设施名称")
    @TableField("HotelAmenityName")
    private String HotelAmenityName;


}
