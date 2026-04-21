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
 * 酒店图片信息
 * </p>
 *
 * @author suzhonghui
 * @since 2024-07-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("hotelimages")
@Schema(name = "Hotelimages对象", description = "酒店图片信息")
public class Hotelimages implements Serializable {

    private static final long serialVersionUID=1L;

    @Schema(name = "HotelCode",description = "酒店编号")
    @TableField("HotelCode")
    private String HotelCode;

    @Schema(name = "ImageID",description = "图片ID")
    @TableField("ImageID")
    private String ImageID;

    @Schema(name = "ImagePath",description = "图片全路径")
    @TableField("ImagePath")
    private String ImagePath;


}
