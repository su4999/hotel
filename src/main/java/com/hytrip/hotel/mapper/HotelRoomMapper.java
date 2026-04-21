package com.hytrip.hotel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hytrip.hotel.bean.HotelRoom;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 基础房型信息 Mapper 接口
 * </p>
 *
 * @author suzhonghui
 * @since 2025-07-28
 */
@Mapper
public interface HotelRoomMapper extends BaseMapper<HotelRoom> {

}
