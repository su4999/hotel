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
 * 酒店详细描述信息
 * </p>
 *
 * @author suzhonghui
 * @since 2024-07-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("hoteldescriptions")
@Schema(name = "Hoteldescriptions对象", description = "酒店详细描述信息")
public class Hoteldescriptions implements Serializable {

    private static final long serialVersionUID=1L;

    @Schema(name = "HotelCode",description = "酒店编号")
    @TableField("HotelCode")
    private String HotelCode;

    @Schema(name = "Overview",description = "概况")
    @TableField("Overview")
    private String Overview;

    @Schema(name = "Location",description = "位置")
    @TableField("Location")
    private String Location;

    @Schema(name = "Exterior",description = "外型")
    @TableField("Exterior")
    private String Exterior;

    @Schema(name = "LobbyAndInterior",description = "大堂和内部")
    @TableField("LobbyAndInterior")
    private String LobbyAndInterior;

    @Schema(name = "LeisureFacilities",description = "休闲设施")
    @TableField("LeisureFacilities")
    private String LeisureFacilities;

    @Schema(name = "Rooms",description = "房间描述")
    @TableField("Rooms")
    private String Rooms;

    @Schema(name = "RestaurantsAndBars",description = "餐厅和酒吧")
    @TableField("RestaurantsAndBars")
    private String RestaurantsAndBars;

    @TableField("FamilyInformation")
    private String FamilyInformation;

    @Schema(name = "OtherInformation",description = "其他信息")
    @TableField("OtherInformation")
    private String OtherInformation;


}
