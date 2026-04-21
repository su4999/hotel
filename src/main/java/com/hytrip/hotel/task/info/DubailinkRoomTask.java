package com.hytrip.hotel.task.info;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.heytrip.common.enums.*;
import com.heytrip.common.request.XCreateOrderRequest;
import com.heytrip.common.request.XSupplierPriceRequest;
import com.heytrip.common.response.base.XRatePlan;
import com.heytrip.common.response.base.XRatePlanDaily;
import com.heytrip.common.response.base.XRoom;
import com.heytrip.common.result.Result;
import com.hytrip.hotel.bean.Hotel;
import com.hytrip.hotel.bean.HotelRoom;
import com.hytrip.hotel.mapper.HotelMapper;
import com.hytrip.hotel.mapper.HotelRoomMapper;
import com.hytrip.hotel.task.ScheduledTask;
import com.hytrip.hotel.util.CommonUtil;
import com.hytrip.hotel.util.HttpClient;
import com.hytrip.hotel.util.HttpClientException;
import com.hytrip.hotel.util.TimeUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @Author: zhong
 * @CreateTime: 2024-10-30  10:38
 * @Description: TODO
 * @Version: 1.0
 */
@Slf4j
@Component
public class DubailinkRoomTask {

    @Resource
    private HotelRoomMapper hotelRoomMapper;

    @Resource
    private HotelMapper hotelMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${dubailink.searchRequest}")
    private String availabilityUrl;

    @Value("${dubailink.searchRequestMySelf}")
    private String searchRequestMySelf;

    @Value("${dubailink.token}")
    public void setToken(String token) {
        // 通过setter方法将值存储到静态map中
        TOKENMAP.put("Authorization", token);
    }

    private static XSupplierPriceRequest input = new XSupplierPriceRequest();
    private static Map TOKENMAP = new HashMap();

    static {
        input.setOccupancy("1");
        input.setQuery("{\"Account\":\"B2B\"}");
        input.setSupplierType("Dubailink");
        input.setCurrency("USD");
    }

    public void process(Integer queueNum) {
        try {
            boolean isOpen = true;
            while (isOpen) {
                if (ScheduledTask.queue.size() > 0) {
                    Hotel hotel = ScheduledTask.queue.poll();
                    if (hotel != null) {
                        for (int day = 1; day < 3; day++) {
                            Integer days = 20 * day;
                            input.setHotelId(hotel.getCode());
                            input.setCheckInDate(TimeUtil.getDateTimeAfterDays(days));
                            input.setCheckOutDate(TimeUtil.getDateTimeAfterDays(days + day));
                            JSONObject responseJSON = null;
                            ObjectMapper objectMapper = new ObjectMapper();
                            try {
                                DateTimeFormatter formatterSec = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
                                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                                DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                                Map<String, Object> queryData = new HashMap<>();
                                String query = input.getQuery();
                                if (StringUtils.isNoneEmpty(query)) {
                                    JSONObject object = JSONObject.parseObject(query);
                                    String nationality = object.getString("Nationality");
                                    LocalDateTime checkInDate = input.getCheckInDate();
                                    LocalDateTime checkOutDate = input.getCheckOutDate();
                                    String occupancy = input.getOccupancy();
                                    String hotelId = input.getHotelId();
                                    if (StringUtils.isNoneEmpty(occupancy) && StringUtils.isNoneEmpty(hotelId) && checkInDate != null && checkOutDate != null) {
                                        Long nights = TimeUtil.getDaysBetweenDates(TimeUtil.getTravcoTime(checkInDate), TimeUtil.getTravcoTime(checkOutDate));
                                        //添加酒店编号
                                        List<Long> hotelList = new LinkedList<>();
                                        hotelList.add(Long.valueOf(hotelId));
                                        queryData.put("hotel_codes", hotelList);
                                        //添加查询日期信息
                                        Map<String, Object> preferences = new HashMap<>();
                                        preferences.put("checkin", TimeUtil.getTravcoTime(checkInDate));
                                        preferences.put("nationality", nationality);
                                        preferences.put("currency", input.getCurrency());
                                        preferences.put("nights", nights);
                                        preferences.put("timeout", 15);
                                        queryData.put("preferences", preferences);
                                        //添加人数信息
                                        List<Map<String, Object>> rooms = new LinkedList<>();
                                        String occupancyAr[] = occupancy.split("_");
                                        Integer adults = 0;
                                        Integer childrens = 0;
                                        Integer inOccupancy = 0;
                                        for (String occupancyStr : occupancyAr) {
                                            Map<String, Object> room = new HashMap<>();
                                            String perNumAr[] = occupancyStr.split("-");
                                            Integer sAdults = Integer.valueOf(perNumAr[0]);
                                            List<Integer> children = new ArrayList<>();
                                            for (int n = 1; n < perNumAr.length; n++) {
                                                int childOld = Integer.valueOf(perNumAr[n]);
                                                if (childOld > 12) {
                                                    sAdults = sAdults + 1;
                                                } else {
                                                    children.add(childOld);
                                                }
                                            }
                                            int childrenNum = children.size();
                                            //获取最大人数
                                            if (sAdults > adults) {
                                                adults = sAdults;
                                            }
                                            if (childrenNum > childrens) {
                                                childrens = children.size();
                                            }
                                            if ((sAdults + childrenNum) > inOccupancy) {
                                                inOccupancy = sAdults + childrenNum;
                                            }
                                            room.put("adults", sAdults + "");
                                            room.put("children", children);
                                            rooms.add(room);
                                        }
                                        queryData.put("rooms", rooms);
                                        try {
                                            String requestJson = objectMapper.writeValueAsString(queryData);
                                            responseJSON = HttpClient.doPostJson(availabilityUrl, requestJson, TOKENMAP);

                                            JSONObject dataOb = responseJSON.getJSONObject("response");
                                            if (dataOb != null) {
                                                JSONArray hotelAr = dataOb.getJSONArray("hotelList");
                                                String currencycode = dataOb.getString("currency");
                                                if (hotelAr != null && hotelAr.size() > 0) {
                                                    List<XRoom> xRooms = new ArrayList<>();
                                                    Map<String, BigDecimal> rateMap = new HashMap<>();
                                                    JSONObject hotelOb = (JSONObject) hotelAr.get(0);
                                                    //酒店名称
                                                    JSONArray rateplanAr = hotelOb.getJSONArray("groupRooms");
                                                    String hotelIdOy = hotelOb.getString("hotel_code");
                                                    int night = hotelOb.getInteger("nights");
                                                    String checkin = hotelOb.getString("checkin");
                                                    if (rateplanAr != null && rateplanAr.size() > 0) {
                                                        for (int m = 0; m < rateplanAr.size(); m++) {
                                                            JSONObject rateplanOb = (JSONObject) rateplanAr.get(m);
                                                            String groupId = rateplanOb.getString("group_id");
                                                            String yRoomName = rateplanOb.getString("name");
                                                            if (yRoomName.contains(" x ") && occupancyAr.length > 1) {
                                                                yRoomName = CommonUtil.findAndReturnRemaining(yRoomName, " x ");
                                                            }
                                                            String roomId = yRoomName.hashCode() + "";
                                                            //清洗roomId
                                                            roomId = CommonUtil.cleanString(roomId).trim();
                                                            String rateName = rateplanOb.getString("boardName");
                                                            String rateId = rateplanOb.getString("boardCode");
                                                            Boolean refundable = rateplanOb.getBoolean("refundable");
                                                            String refundableUntil = rateplanOb.getString("refundableUntil");
                                                            JSONArray cancellations = rateplanOb.getJSONArray("cancellationPolicyBreakdown");
                                                            JSONObject groupPriceOb = rateplanOb.getJSONObject("groupPrice");
                                                            if (groupPriceOb != null) {
                                                                BigDecimal totalPrice = groupPriceOb.getBigDecimal("amount");
                                                                if (totalPrice != null) {
                                                                    String rateKey = roomId + "_" + rateId;
                                                                    BigDecimal comPrice = rateMap.get(rateKey);
                                                                    if (comPrice != null) {
                                                                        if (comPrice.compareTo(totalPrice) > 0) {
                                                                            rateMap.put(rateKey, comPrice);
                                                                        } else
                                                                            continue;
                                                                    } else {
                                                                        rateMap.put(rateKey, totalPrice);
                                                                    }
                                                                    totalPrice = totalPrice.divide(new BigDecimal(occupancyAr.length), 2, RoundingMode.HALF_UP);
                                                                    String priceStr = totalPrice.divide(new BigDecimal(night), 2, RoundingMode.HALF_UP).toString();
                                                                    List<String> dateList = TimeUtil.generateDateList(checkin, night);
                                                                    List<XRatePlanDaily> xRatePlanDailyList = new ArrayList<>();
                                                                    for (String dateStr : dateList) {
                                                                        XRatePlanDaily xRatePlanDaily = new XRatePlanDaily();
                                                                        xRatePlanDaily.setAvailable(1);
                                                                        xRatePlanDaily.setMemberPrice("0");
                                                                        xRatePlanDaily.setPayType(XEnumPayType.PREPAID);
                                                                        xRatePlanDaily.setPrice(priceStr);
                                                                        xRatePlanDaily.setBasePrice(priceStr);
                                                                        xRatePlanDaily.setDate(LocalDate.parse(dateStr, formatter));
                                                                        xRatePlanDaily.setCurrency(XEnumCurrency.valueOf(currencycode != null ? currencycode : "USD"));
                                                                        xRatePlanDailyList.add(xRatePlanDaily);
                                                                    }
                                                                    XRoom xRoom = new XRoom();
                                                                    List<XRatePlan> xRatePlans = new ArrayList<>();
                                                                    XRatePlan xRatePlan = new XRatePlan();
                                                                    xRatePlan.setWindow(XEnumWindow.UNKNOWN);
                                                                    xRoom.setRoomName(yRoomName);
                                                                    xRoom.setRoomId(roomId);
                                                                    xRoom.setRoomNameEn(yRoomName);

                                                                    xRoom.setBedType(XEnumBedType.UNKNOWN);
                                                                    xRoom.setMaxOccupancy(inOccupancy);
                                                                    XRoom.XRoomMaxOccupancy maxOccupancy = new XRoom.XRoomMaxOccupancy();
                                                                    //难以判断
                                                                    xRoom.setMaxOccupancyInfo(maxOccupancy);
                                                                    xRatePlan.setRatePlanId(rateId);
                                                                    xRatePlan.setRatePlanName(rateName);
                                                                    xRatePlan.setCurrency(XEnumCurrency.valueOf(currencycode != null ? currencycode : "USD"));
                                                                    xRatePlan.setAvailable(1);
                                                                    xRatePlan.setDawnRoom(false);
                                                                    xRatePlan.setHourlyRoom(false);
                                                                    xRatePlan.setPrice(totalPrice.toPlainString());
                                                                    xRatePlan.setBasePrice(totalPrice.toPlainString());
                                                                    xRatePlan.setPayType(XEnumPayType.PREPAID);
                                                                    xRatePlan.setMaxOccupancy(inOccupancy);
                                                                    if (xRatePlanDailyList.size() > 0) {
                                                                        xRatePlan.setDailys(xRatePlanDailyList);
                                                                    }
                                                                    switch (rateName) {
                                                                        case "Breakfast":
                                                                            xRatePlan.setMealType(XMealType.SPECIFY);
                                                                            xRatePlan.setBreakfast(inOccupancy);
                                                                            xRatePlan.setLunch(0);
                                                                            xRatePlan.setDinner(0);
                                                                            break;
                                                                        case "All Inclusive":
                                                                            xRatePlan.setMealType(XMealType.ALL);
                                                                            break;
                                                                        case "Half Board":
                                                                            xRatePlan.setMealType(XMealType.HALF);
                                                                            break;
                                                                        case "Full Board":
                                                                            xRatePlan.setMealType(XMealType.ALL);
                                                                            break;
                                                                        default:
                                                                            xRatePlan.setMealType(XMealType.SPECIFY);
                                                                            xRatePlan.setBreakfast(0);
                                                                            xRatePlan.setBreakfast(0);
                                                                            xRatePlan.setLunch(0);
                                                                            xRatePlan.setDinner(0);
                                                                            break;
                                                                    }
                                                                    if (!refundable || TimeUtil.compareDate(refundableUntil)) {
                                                                        xRatePlan.setCancelable(false);
                                                                    } else {
                                                                        if (cancellations.size() == 1) {
                                                                            JSONObject cancelableOb = (JSONObject) cancellations.get(0);
                                                                            BigDecimal cancelPrice = cancelableOb.getBigDecimal("amount");
                                                                            cancelPrice = cancelPrice.divide(new BigDecimal(occupancyAr.length), 2, RoundingMode.HALF_UP);
                                                                            xRatePlan.setCancelable(true);
                                                                            List<XRatePlan.XCancelRule> cancelRules = new ArrayList<>();
                                                                            XRatePlan.XCancelRule cancelRuleFree = new XRatePlan.XCancelRule();
                                                                            int hours = TimeUtil.getHoursDifference(checkin, refundableUntil);
                                                                            String localTimeAr[] = TimeUtil.convertTime(refundableUntil);
                                                                            cancelRuleFree.setDesc("从入住日24点往前推" + hours + "小时，往后扣费取消");
                                                                            cancelRuleFree.setDeductType(XEnumDeductType.PERCENT);
                                                                            cancelRuleFree.setIsAfter(true);
                                                                            cancelRuleFree.setHours(hours);
                                                                            cancelRuleFree.setStartTime(format.format(LocalDateTime.parse(localTimeAr[0], formatterSec)));
                                                                            cancelRuleFree.setEndTime(format.format(checkOutDate));
                                                                            cancelRuleFree.setDescOrig(localTimeAr[1] + "至" + TimeUtil.convertToUTC(checkOutDate) + "扣100%");
                                                                            cancelRuleFree.setStartTimeOrig(localTimeAr[1]);
                                                                            cancelRuleFree.setEndTimeOrig(TimeUtil.convertToUTC(checkOutDate));
                                                                            cancelRuleFree.setDeductValue(cancelPrice.toPlainString());
                                                                            cancelRules.add(cancelRuleFree);
                                                                            XRatePlan.XCancelRule cancelRule = new XRatePlan.XCancelRule();
                                                                            cancelRule.setDesc("从入住日24点往前推" + hours + "小时，往前免费取消");
                                                                            cancelRule.setDeductType(XEnumDeductType.FREE);
                                                                            cancelRule.setIsAfter(false);
                                                                            cancelRule.setHours(hours);
                                                                            cancelRule.setDeductValue("0.00");
                                                                            cancelRule.setDescOrig(localTimeAr[1] + "前可免费取消");
                                                                            cancelRule.setStartTime(formatterSec.format(LocalDateTime.now()));
                                                                            cancelRule.setEndTime(localTimeAr[0]);
                                                                            cancelRule.setStartTimeOrig(TimeUtil.convertToUTC(LocalDateTime.now()));
                                                                            cancelRule.setEndTimeOrig(localTimeAr[1]);
                                                                            cancelRules.add(cancelRule);
                                                                            xRatePlan.setCancelRules(cancelRules);
                                                                        } else {
                                                                            throw new RuntimeException("取消结构异常！酒店是" + hotelIdOy + "-时间是" + checkin);
                                                                        }
                                                                    }
                                                                    xRatePlans.add(xRatePlan);
                                                                    xRoom.setRatePlans(xRatePlans);
                                                                    xRooms.add(xRoom);
                                                                }
                                                            }
                                                        }
                                                    }
                                                    if (!xRooms.isEmpty()) {
                                                        log.info("线程" + queueNum + "=酒店" + hotel.getCode() + "数据入库");
                                                        //清洗报价
                                                        xRooms = integrateRatePlans(xRooms);
                                                        for (XRoom room : xRooms) {
                                                            List<XRatePlan> rateLists = room.getRatePlans();
                                                            for (XRatePlan ratePlan : rateLists) {
                                                                HotelRoom hotelRoom = new HotelRoom();
                                                                hotelRoom.setRoomId(room.getRoomId());
                                                                hotelRoom.setRoomName(room.getRoomName());
                                                                hotelRoom.setRatePlanId(ratePlan.getRatePlanId());
                                                                hotelRoom.setRatePlanName(ratePlan.getRatePlanName());
                                                                hotelRoom.setHotelCode(hotel.getCode());
                                                                hotelRoom.setBedTypeDesc(room.getBedTypeDesc());
                                                                hotelRoom.setHotelName(hotel.getHotelName());
                                                                HotelRoom hRoom = hotelRoomMapper.selectOne(new QueryWrapper<HotelRoom>().eq("hotel_code", hotelRoom.getHotelCode()).eq("room_id", hotelRoom.getRoomId()).eq("rate_plan_id", hotelRoom.getRatePlanId()));
                                                                if (hRoom == null) {
                                                                    hotelRoomMapper.insert(hotelRoom);
                                                                }
                                                            }
                                                        }
                                                    }
                                                    break;
                                                }
                                            }
                                        } catch (JsonProcessingException e) {
                                            log.error("查价接口异常，对应的酒店是=" + hotel.getCode());
                                        }
                                    }
                                }
                            } catch (Exception e) {
                                log.error("查价接口异常，对应的酒店是=" + hotel.getCode());
                            }
                        }
                    }
                } else
                    Thread.sleep(10000);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void processList(Integer queueNum) {
        try {
            boolean isOpen = true;
            while (isOpen) {
                if (ScheduledTask.queueList.size() > 0) {
                    List<String> hotels = ScheduledTask.queueList.poll();
                    if (hotels != null && hotels.size() > 0) {
                        for (int day = 1; day < 3; day++) {
                            Integer days = 20 * day;
                            input.setHotelId(JSONArray.toJSONString(hotels));
                            input.setCheckInDate(TimeUtil.getDateTimeAfterDays(days));
                            input.setCheckOutDate(TimeUtil.getDateTimeAfterDays(days + day));
                            JSONObject responseJSON = null;
                            ObjectMapper objectMapper = new ObjectMapper();
                            try {
                                DateTimeFormatter formatterSec = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
                                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                                DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                                Map<String, Object> queryData = new HashMap<>();
                                String query = input.getQuery();
                                if (StringUtils.isNoneEmpty(query)) {
                                    JSONObject object = JSONObject.parseObject(query);
                                    String nationality = object.getString("Nationality");
                                    LocalDateTime checkInDate = input.getCheckInDate();
                                    LocalDateTime checkOutDate = input.getCheckOutDate();
                                    String occupancy = input.getOccupancy();
                                    String hotelId = input.getHotelId();
                                    if (StringUtils.isNoneEmpty(occupancy) && StringUtils.isNoneEmpty(hotelId) && checkInDate != null && checkOutDate != null) {
                                        Long nights = TimeUtil.getDaysBetweenDates(TimeUtil.getTravcoTime(checkInDate), TimeUtil.getTravcoTime(checkOutDate));
                                        //添加酒店编号
                                        queryData.put("hotel_codes", hotels);
                                        //添加查询日期信息
                                        Map<String, Object> preferences = new HashMap<>();
                                        preferences.put("checkin", TimeUtil.getTravcoTime(checkInDate));
                                        preferences.put("nationality", nationality);
                                        preferences.put("currency", input.getCurrency());
                                        preferences.put("nights", nights);
                                        preferences.put("timeout", 15);
                                        queryData.put("preferences", preferences);
                                        //添加人数信息
                                        List<Map<String, Object>> rooms = new LinkedList<>();
                                        String occupancyAr[] = occupancy.split("_");
                                        Integer adults = 0;
                                        Integer childrens = 0;
                                        Integer inOccupancy = 0;
                                        for (String occupancyStr : occupancyAr) {
                                            Map<String, Object> room = new HashMap<>();
                                            String perNumAr[] = occupancyStr.split("-");
                                            Integer sAdults = Integer.valueOf(perNumAr[0]);
                                            List<Integer> children = new ArrayList<>();
                                            for (int n = 1; n < perNumAr.length; n++) {
                                                int childOld = Integer.valueOf(perNumAr[n]);
                                                if (childOld > 12) {
                                                    sAdults = sAdults + 1;
                                                } else {
                                                    children.add(childOld);
                                                }
                                            }
                                            int childrenNum = children.size();
                                            //获取最大人数
                                            if (sAdults > adults) {
                                                adults = sAdults;
                                            }
                                            if (childrenNum > childrens) {
                                                childrens = children.size();
                                            }
                                            if ((sAdults + childrenNum) > inOccupancy) {
                                                inOccupancy = sAdults + childrenNum;
                                            }
                                            room.put("adults", sAdults + "");
                                            room.put("children", children);
                                            rooms.add(room);
                                        }
                                        queryData.put("rooms", rooms);
                                        try {
                                            String requestJson = objectMapper.writeValueAsString(queryData);
                                            responseJSON = HttpClient.doPostJson(availabilityUrl, requestJson, TOKENMAP);

                                            JSONObject dataOb = responseJSON.getJSONObject("response");
                                            if (dataOb != null) {
                                                JSONArray hotelAr = dataOb.getJSONArray("hotelList");
                                                String currencycode = dataOb.getString("currency");
                                                if (hotelAr != null && hotelAr.size() > 0) {
                                                    List<XRoom> xRooms = new ArrayList<>();
                                                    Map<String, BigDecimal> rateMap = new HashMap<>();
                                                    for (Object hotelO : hotelAr) {
                                                        JSONObject hotelOb = (JSONObject) hotelO;
                                                        //酒店名称
                                                        JSONArray rateplanAr = hotelOb.getJSONArray("groupRooms");
                                                        String hotelIdOy = hotelOb.getString("hotel_code");
                                                        int night = hotelOb.getInteger("nights");
                                                        String checkin = hotelOb.getString("checkin");
                                                        if (rateplanAr != null && rateplanAr.size() > 0) {
                                                            for (int m = 0; m < rateplanAr.size(); m++) {
                                                                JSONObject rateplanOb = (JSONObject) rateplanAr.get(m);
                                                                String groupId = rateplanOb.getString("group_id");
                                                                String yRoomName = rateplanOb.getString("name");
                                                                if (yRoomName.contains(" x ") && occupancyAr.length > 1) {
                                                                    yRoomName = CommonUtil.findAndReturnRemaining(yRoomName, " x ");
                                                                }
                                                                String roomId = yRoomName.hashCode() + "";
                                                                //清洗roomId
                                                                roomId = CommonUtil.cleanString(roomId).trim();
                                                                String rateName = rateplanOb.getString("boardName");
                                                                String rateId = rateplanOb.getString("boardCode");
                                                                Boolean refundable = rateplanOb.getBoolean("refundable");
                                                                String refundableUntil = rateplanOb.getString("refundableUntil");
                                                                JSONArray cancellations = rateplanOb.getJSONArray("cancellationPolicyBreakdown");
                                                                JSONObject groupPriceOb = rateplanOb.getJSONObject("groupPrice");
                                                                if (groupPriceOb != null) {
                                                                    BigDecimal totalPrice = groupPriceOb.getBigDecimal("amount");
                                                                    if (totalPrice != null) {
                                                                        String rateKey = roomId + "_" + rateId;
                                                                        BigDecimal comPrice = rateMap.get(rateKey);
                                                                        if (comPrice != null) {
                                                                            if (comPrice.compareTo(totalPrice) > 0) {
                                                                                rateMap.put(rateKey, comPrice);
                                                                            } else
                                                                                continue;
                                                                        } else {
                                                                            rateMap.put(rateKey, totalPrice);
                                                                        }
                                                                        totalPrice = totalPrice.divide(new BigDecimal(occupancyAr.length), 2, RoundingMode.HALF_UP);
                                                                        String priceStr = totalPrice.divide(new BigDecimal(night), 2, RoundingMode.HALF_UP).toString();
                                                                        List<String> dateList = TimeUtil.generateDateList(checkin, night);
                                                                        List<XRatePlanDaily> xRatePlanDailyList = new ArrayList<>();
                                                                        for (String dateStr : dateList) {
                                                                            XRatePlanDaily xRatePlanDaily = new XRatePlanDaily();
                                                                            xRatePlanDaily.setAvailable(1);
                                                                            xRatePlanDaily.setMemberPrice("0");
                                                                            xRatePlanDaily.setPayType(XEnumPayType.PREPAID);
                                                                            xRatePlanDaily.setPrice(priceStr);
                                                                            xRatePlanDaily.setBasePrice(priceStr);
                                                                            xRatePlanDaily.setDate(LocalDate.parse(dateStr, formatter));
                                                                            xRatePlanDaily.setCurrency(XEnumCurrency.valueOf(currencycode != null ? currencycode : "USD"));
                                                                            xRatePlanDailyList.add(xRatePlanDaily);
                                                                        }
                                                                        XRoom xRoom = new XRoom();
                                                                        List<XRatePlan> xRatePlans = new ArrayList<>();
                                                                        XRatePlan xRatePlan = new XRatePlan();
                                                                        xRatePlan.setWindow(XEnumWindow.UNKNOWN);
                                                                        xRoom.setRoomName(yRoomName);
                                                                        xRoom.setRoomId(roomId);
                                                                        xRoom.setRoomNameEn(yRoomName);

                                                                        xRoom.setBedType(XEnumBedType.UNKNOWN);
                                                                        xRoom.setMaxOccupancy(inOccupancy);
                                                                        XRoom.XRoomMaxOccupancy maxOccupancy = new XRoom.XRoomMaxOccupancy();
                                                                        //难以判断
                                                                        xRoom.setMaxOccupancyInfo(maxOccupancy);
                                                                        xRatePlan.setRatePlanId(rateId);
                                                                        xRatePlan.setRatePlanName(rateName);
                                                                        xRatePlan.setCurrency(XEnumCurrency.valueOf(currencycode != null ? currencycode : "USD"));
                                                                        xRatePlan.setAvailable(1);
                                                                        xRatePlan.setDawnRoom(false);
                                                                        xRatePlan.setHourlyRoom(false);
                                                                        xRatePlan.setPrice(totalPrice.toPlainString());
                                                                        xRatePlan.setBasePrice(totalPrice.toPlainString());
                                                                        xRatePlan.setPayType(XEnumPayType.PREPAID);
                                                                        xRatePlan.setMaxOccupancy(inOccupancy);
                                                                        if (xRatePlanDailyList.size() > 0) {
                                                                            xRatePlan.setDailys(xRatePlanDailyList);
                                                                        }
                                                                        switch (rateName) {
                                                                            case "Breakfast":
                                                                                xRatePlan.setMealType(XMealType.SPECIFY);
                                                                                xRatePlan.setBreakfast(inOccupancy);
                                                                                xRatePlan.setLunch(0);
                                                                                xRatePlan.setDinner(0);
                                                                                break;
                                                                            case "All Inclusive":
                                                                                xRatePlan.setMealType(XMealType.ALL);
                                                                                break;
                                                                            case "Half Board":
                                                                                xRatePlan.setMealType(XMealType.HALF);
                                                                                break;
                                                                            case "Full Board":
                                                                                xRatePlan.setMealType(XMealType.ALL);
                                                                                break;
                                                                            default:
                                                                                xRatePlan.setMealType(XMealType.SPECIFY);
                                                                                xRatePlan.setBreakfast(0);
                                                                                xRatePlan.setBreakfast(0);
                                                                                xRatePlan.setLunch(0);
                                                                                xRatePlan.setDinner(0);
                                                                                break;
                                                                        }
                                                                        if (!refundable || TimeUtil.compareDate(refundableUntil)) {
                                                                            xRatePlan.setCancelable(false);
                                                                        } else {
                                                                            if (cancellations.size() == 1) {
                                                                                JSONObject cancelableOb = (JSONObject) cancellations.get(0);
                                                                                BigDecimal cancelPrice = cancelableOb.getBigDecimal("amount");
                                                                                cancelPrice = cancelPrice.divide(new BigDecimal(occupancyAr.length), 2, RoundingMode.HALF_UP);
                                                                                xRatePlan.setCancelable(true);
                                                                                List<XRatePlan.XCancelRule> cancelRules = new ArrayList<>();
                                                                                XRatePlan.XCancelRule cancelRuleFree = new XRatePlan.XCancelRule();
                                                                                int hours = TimeUtil.getHoursDifference(checkin, refundableUntil);
                                                                                String localTimeAr[] = TimeUtil.convertTime(refundableUntil);
                                                                                cancelRuleFree.setDesc("从入住日24点往前推" + hours + "小时，往后扣费取消");
                                                                                cancelRuleFree.setDeductType(XEnumDeductType.PERCENT);
                                                                                cancelRuleFree.setIsAfter(true);
                                                                                cancelRuleFree.setHours(hours);
                                                                                cancelRuleFree.setStartTime(format.format(LocalDateTime.parse(localTimeAr[0], formatterSec)));
                                                                                cancelRuleFree.setEndTime(format.format(checkOutDate));
                                                                                cancelRuleFree.setDescOrig(localTimeAr[1] + "至" + TimeUtil.convertToUTC(checkOutDate) + "扣100%");
                                                                                cancelRuleFree.setStartTimeOrig(localTimeAr[1]);
                                                                                cancelRuleFree.setEndTimeOrig(TimeUtil.convertToUTC(checkOutDate));
                                                                                cancelRuleFree.setDeductValue(cancelPrice.toPlainString());
                                                                                cancelRules.add(cancelRuleFree);
                                                                                XRatePlan.XCancelRule cancelRule = new XRatePlan.XCancelRule();
                                                                                cancelRule.setDesc("从入住日24点往前推" + hours + "小时，往前免费取消");
                                                                                cancelRule.setDeductType(XEnumDeductType.FREE);
                                                                                cancelRule.setIsAfter(false);
                                                                                cancelRule.setHours(hours);
                                                                                cancelRule.setDeductValue("0.00");
                                                                                cancelRule.setDescOrig(localTimeAr[1] + "前可免费取消");
                                                                                cancelRule.setStartTime(formatterSec.format(LocalDateTime.now()));
                                                                                cancelRule.setEndTime(localTimeAr[0]);
                                                                                cancelRule.setStartTimeOrig(TimeUtil.convertToUTC(LocalDateTime.now()));
                                                                                cancelRule.setEndTimeOrig(localTimeAr[1]);
                                                                                cancelRules.add(cancelRule);
                                                                                xRatePlan.setCancelRules(cancelRules);
                                                                            } else {
                                                                                throw new RuntimeException("取消结构异常！酒店是" + hotelIdOy + "-时间是" + checkin);
                                                                            }
                                                                        }
                                                                        xRatePlans.add(xRatePlan);
                                                                        xRoom.setRatePlans(xRatePlans);
                                                                        xRooms.add(xRoom);
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        if (!xRooms.isEmpty()) {
                                                            log.info("线程" + queueNum + "=酒店" + hotelIdOy + "数据入库");
                                                            //清洗报价
                                                            xRooms = integrateRatePlans(xRooms);
                                                            for (XRoom room : xRooms) {
                                                                List<XRatePlan> rateLists = room.getRatePlans();
                                                                for (XRatePlan ratePlan : rateLists) {
                                                                    HotelRoom hotelRoom = new HotelRoom();
                                                                    hotelRoom.setRoomId(room.getRoomId());
                                                                    hotelRoom.setRoomName(room.getRoomName());
                                                                    hotelRoom.setRatePlanId(ratePlan.getRatePlanId());
                                                                    hotelRoom.setRatePlanName(ratePlan.getRatePlanName());
                                                                    hotelRoom.setHotelCode(hotelIdOy);
                                                                    hotelRoom.setBedTypeDesc(room.getBedTypeDesc());
                                                                    hotelRoom.setHotelName("");
                                                                    HotelRoom hRoom = hotelRoomMapper.selectOne(new QueryWrapper<HotelRoom>().eq("hotel_code", hotelRoom.getHotelCode()).eq("room_id", hotelRoom.getRoomId()).eq("rate_plan_id", hotelRoom.getRatePlanId()));
                                                                    if (hRoom == null) {
                                                                        hotelRoomMapper.insert(hotelRoom);
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        } catch (JsonProcessingException e) {
                                            log.error("查价接口异常，对应的酒店是=" + hotelId + "时间是=" + LocalDateTime.now());
                                        }
                                    }
                                }
                            } catch (Exception e) {
                                log.error("查价接口异常" + LocalDateTime.now());
                            }
                        }
                    }
                } else
                    log.info("抓取完毕" + LocalDateTime.now());
                Thread.sleep(10000);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void processListByMy(Integer queueNum) {
        try {
            boolean isOpen = true;
            while (isOpen) {
                if (ScheduledTask.queueList.size() > 0) {
                    List<String> hotels = ScheduledTask.queueList.poll();
                    if (hotels != null && hotels.size() > 0) {
                        for (int day = 1; day < 4; day++) {
                            Integer days = 10 * day;
                            input.setHotelIds(String.join(",", hotels));
                            input.setCheckInDate(TimeUtil.getDateTimeAfterDaysOut(days));
                            input.setCheckOutDate(TimeUtil.getDateTimeAfterDaysOut(days + day));
                            JSONObject responseJSON = null;
                            try {
                                String query = input.getQuery();
                                if (StringUtils.isNoneEmpty(query)) {
                                    LocalDateTime checkInDate = input.getCheckInDate();
                                    LocalDateTime checkOutDate = input.getCheckOutDate();
                                    String occupancy = input.getOccupancy();
                                    String hotelId = input.getHotelIds();
                                    if (StringUtils.isNoneEmpty(occupancy) && StringUtils.isNoneEmpty(hotelId) && checkInDate != null && checkOutDate != null) {
                                        try {
                                            Map<String, String> param = objectMapper.convertValue(input, new TypeReference<Map<String, String>>() {});
                                            responseJSON = HttpClient.doGetJson(searchRequestMySelf, param, null);

                                            JSONObject dataOb = responseJSON.getJSONObject("data");
                                            if (dataOb != null) {
                                                for (String hotelKey : dataOb.keySet()) {
                                                    String xroomStr = dataOb.getString(hotelKey);
                                                    List<XRoom> xRooms = JSONArray.parseArray(xroomStr,XRoom.class);
                                                    if (xRooms != null) {
                                                        if (!xRooms.isEmpty()) {
                                                            log.info("线程" + queueNum + "=酒店" + hotelKey + "数据入库");
                                                            //清洗报价
                                                            xRooms = integrateRatePlans(xRooms);
                                                            for (XRoom room : xRooms) {
                                                                List<XRatePlan> rateLists = room.getRatePlans();
                                                                for (XRatePlan ratePlan : rateLists) {
                                                                    HotelRoom hotelRoom = new HotelRoom();
                                                                    hotelRoom.setRoomId(room.getRoomId());
                                                                    hotelRoom.setRoomName(room.getRoomName());
                                                                    hotelRoom.setRatePlanId(ratePlan.getRatePlanId());
                                                                    hotelRoom.setRatePlanName(ratePlan.getRatePlanName());
                                                                    hotelRoom.setHotelCode(hotelKey);
                                                                    hotelRoom.setBedTypeDesc(room.getBedTypeDesc());
                                                                    hotelRoom.setHotelName("");
                                                                    HotelRoom hRoom = hotelRoomMapper.selectOne(new QueryWrapper<HotelRoom>().eq("hotel_code", hotelRoom.getHotelCode()).eq("room_id", hotelRoom.getRoomId()).eq("rate_plan_id", hotelRoom.getRatePlanId()));
                                                                    if (hRoom == null) {
                                                                        hotelRoomMapper.insert(hotelRoom);
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                break;
                                            }
                                        } catch (Exception e) {
                                            log.error("查价接口异常，对应的酒店是=" + hotelId + "时间是=" + LocalDateTime.now());
                                        }
                                    }
                                }
                            } catch (Exception e) {
                                log.error("查价接口异常" + LocalDateTime.now());
                            }
                        }
                    }
                } else
                    log.info("抓取完毕" + LocalDateTime.now());
                Thread.sleep(10000);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 整合List<List<XRoom>>
     *
     * @param
     * @return
     */

    public void processHotel(Integer queueNum) {
        {
            log.info("开启线程" + queueNum);
            Boolean isOpen = true;
            while (isOpen) {
                if (ScheduledTask.queueNum.size() > 0) {
                    Integer n = ScheduledTask.queueNum.poll();
                    if (n != null) {
                        String pageJson = "{\n" +
                                "    \"limit\": 1000,\n" +
                                "    \"page\": " + n + "\n" +
                                "}";
                        Integer num = 0;
                        while (isOpen) {
                            num++;
                            try {
                                JSONObject jsonHotel = HttpClient.doPostJson("http://api.content.tripstickconnect.com/hotels-list", pageJson, null);
                                JSONArray hotelAr = jsonHotel.getJSONArray("hotels");
                                if (hotelAr != null && hotelAr.size() > 0) {
                                    List<Hotel> hotelList = JSON.parseArray(hotelAr.toJSONString(), Hotel.class);
                                    for (Hotel hotel : hotelList) {
                                        Hotel ho = hotelMapper.selectOne(new QueryWrapper<Hotel>().eq("code", hotel.getCode()));
                                        if (ho == null || StringUtils.isEmpty(ho.getCode())) {
                                            hotelMapper.insert(hotel);
                                        } else {
                                            log.info("酒店名称是" + ho.getCode() + "-" + ho.getHotelName() + "_源城市" + ho.getCityName() + "_" + ho.getCityCode() + "==现城市" + hotel.getCityName() + "_" + hotel.getCityCode());
                                        }
//                                        hotelMapper.insert(hotel);
                                    }
                                }
                                break;
                            } catch (Exception e) {
                                if (num == 5) {
                                    log.error("获取第" + n + "页数据异常");
                                    break;
                                }
                            }
                        }
                    }
                } else {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
    }

    public static List<XRoom> integrateRatePlans(List<XRoom> inputRooms) {
        Map<String, XRoom> roomMap = new HashMap<>();

        for (XRoom room : inputRooms) {
            String roomName = room.getRoomName();

            if (!roomMap.containsKey(roomName)) {
                XRoom newRoom = new XRoom();
                newRoom.setRoomId(room.getRoomId());
                newRoom.setRoomName(room.getRoomName());
                newRoom.setRoomNameEn(room.getRoomNameEn());
                newRoom.setDescription(room.getDescription());
                newRoom.setRoomQuantity(room.getRoomQuantity());
                newRoom.setWiredBroadband(room.getWiredBroadband());
                newRoom.setWirelessWideband(room.getWirelessWideband());
                newRoom.setExt(room.getExt());
                newRoom.setMaxOccupancy(room.getMaxOccupancy());
                newRoom.setMaxOccupancyInfo(room.getMaxOccupancyInfo());
                newRoom.setBedType(room.getBedType());
                newRoom.setBedTypeDesc(room.getBedTypeDesc());
                newRoom.setBedTypeDescEn(room.getBedTypeDescEn());
                newRoom.setBedRooms(room.getBedRooms());
                newRoom.setWindow(room.getWindow());
                newRoom.setBathRoomType(room.getBathRoomType());
                newRoom.setFloor(room.getFloor());
                newRoom.setArea(room.getArea());
                newRoom.setViews(room.getViews());
                newRoom.setBedWidth(room.getBedWidth());
                newRoom.setNoSmoking(room.getNoSmoking());
                newRoom.setImages(room.getImages());
                newRoom.setMinPrice(room.getMinPrice());
                newRoom.setMinBasePrice(room.getMinBasePrice());
                newRoom.setFacilities(room.getFacilities());
                newRoom.setRatePlans(new ArrayList<>());

                roomMap.put(roomName, newRoom);
            }

            XRoom existingRoom = roomMap.get(roomName);
            existingRoom.getRatePlans().addAll(room.getRatePlans());
        }

        return new ArrayList<>(roomMap.values());
    }
}
