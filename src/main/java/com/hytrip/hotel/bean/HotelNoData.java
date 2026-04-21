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
 * @since 2025-04-08
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("hotel_no_data")
@Schema(name = "HotelNoData对象", description = "")
public class HotelNoData implements Serializable {

    private static final long serialVersionUID=1L;

    @TableField("hotel_code")
    private String hotelCode;

    @TableField("hotel_no")
    private Integer hotelNo;

    @TableField("check_in")
    private String checkIn;

    @TableField("check_out")
    private String checkOut;

    @TableField("b_o_c")
    private String bOC;

    @TableField("hotel_status")
    private String hotelStatus;

    @TableField("log_in")
    private String logIn;

    @TableField("log_out")
    private String logOut;
}
