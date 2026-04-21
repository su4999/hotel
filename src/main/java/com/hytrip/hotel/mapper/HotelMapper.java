package com.hytrip.hotel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hytrip.hotel.bean.Hotel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author suzhonghui
 * @since 2024-07-24
 */
@Mapper
public interface HotelMapper extends BaseMapper<Hotel> {
////    @Select("select h.HotelCode from hotel h LEFT JOIN nationalityrestrictions n ON h.HotelCode = n.hotel_code  GROUP BY h.HotelCode ")
//    @Select("SELECT HotelCode FROM hotel UNION SELECT HotelCode FROM hotel_toc")
//    List<String> selectHotelCode();
//
//    @Select("SELECT * FROM hotel WHERE code = #{cdoe} UNION SELECT * FROM hotel_toc WHERE code = #{code} LIMIT 1")
//    Hotel selectByHotelCode(@Param("hotelCode") String hotelCode);

    @Select("SELECT * FROM hotel WHERE code = #{code} LIMIT 1")
    Hotel selectByHotelCode(@Param("code") String code);

    @Select("select h.code from hotel h GROUP BY h.code ")
    List<String> selectNewHotelCode();

    @Select("select h.code,h.hotel_name from hotel h GROUP BY h.code")
    List<Hotel> selectHotelMainInfo();

}
