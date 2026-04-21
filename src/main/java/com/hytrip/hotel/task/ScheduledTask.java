package com.hytrip.hotel.task;

import com.hytrip.hotel.bean.Hotel;
import com.hytrip.hotel.mapper.HotelMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;

/**
 * 定时任务
 *
 * @Author: zhong
 * @CreateTime: 2024-10-30  13:54
 * @Description: TODO
 * @Version: 1.0
 */
@Slf4j
@Component
public class ScheduledTask {

    @Resource
    private HotelMapper hotelMapper;

    public static ConcurrentLinkedQueue<List<String>> queueList = new ConcurrentLinkedQueue<>();
    public static ConcurrentLinkedQueue<Hotel> queue = new ConcurrentLinkedQueue<>();

    public static ConcurrentLinkedQueue<Integer> queueNum = new ConcurrentLinkedQueue<>();

//    @Scheduled(fixedRateString = "${dubailink.taskTime:360000}")
//    public void getDataTask() {
//        List<Hotel> hotelCodes = hotelMapper.selectHotelMainInfo();
//        queue = hotelCodes.stream()
//                .collect(Collectors.toCollection(ConcurrentLinkedQueue::new));
//    }

    @Scheduled(fixedRateString = "${dubailink.taskTime:360000}")
    public void getDataListTask() {
        List<String> hotelCodes = hotelMapper.selectNewHotelCode();
        Collections.shuffle(hotelCodes);
        List<List<String>> hotelList = getSplit(hotelCodes,30);
        queueList = hotelList.stream()
                .collect(Collectors.toCollection(ConcurrentLinkedQueue::new));
    }

    @Scheduled(fixedRateString = "1800000")
    public void getDataNumTask() {
        log.info("剩余的酒店==================================================" + queue.size());
    }

    private List<List<String>> getSplit(List<String> list, int num) {

        List<List<String>> result = new ArrayList<>();

        if (list == null || list.isEmpty() || num <= 0) {
            return result;
        }

        for (int i = 0; i < list.size(); i += num) {
            int end = Math.min(i + num, list.size());
            result.add(list.subList(i, end));
        }

        return result;
    }
}
