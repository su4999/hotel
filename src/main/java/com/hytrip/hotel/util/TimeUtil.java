package com.hytrip.hotel.util;

import lombok.extern.slf4j.Slf4j;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/**
 * @Author: zhong
 * @CreateTime: 2024-05-16  16:07
 * @Description: TODO
 * @Version: 1.0
 */
@Slf4j
public class TimeUtil {
    /**
     * 获取日期集合
     * @param startStr
     * @param endStr
     * @return
     */

    public static Map<String, String> getNextDayMap(String startStr, String endStr) {
        Map<String, String> resultMap = new LinkedHashMap<>();
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date startDate = sdf.parse(startStr);
            Date endDate = sdf.parse(endStr);

            while (startDate.compareTo(endDate) <= 0) {
                Date nextDay = new Date(startDate.getTime() + 24 * 60 * 60 * 1000);
                resultMap.put(sdf.format(startDate), sdf.format(nextDay));
                startDate = nextDay;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
//        log.info("时间是=" + resultMap.toString());
        return resultMap;
    }

    public static String convertToUTC(LocalDateTime localDateTime) {
        // 将输入的 LocalDateTime 视为在 Asia/Shanghai 时区
        ZonedDateTime shanghaiTime = localDateTime.atZone(ZoneId.of("Asia/Shanghai"));

        // 转换为 UTC 时区时间
        ZonedDateTime utcTime = shanghaiTime.withZoneSameInstant(ZoneId.of("GMT"));

        // 格式化输出为目标格式 (ISO 8601)
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
        return utcTime.format(formatter);
    }

    /**
     * 根据抽取的月份的个数获取末期时间
     * @param needMoth
     * @return
     */
    public static String getMothEndDate(int needMoth){
        LocalDate currentDate = LocalDate.now();
        int nextTwoMonth = currentDate.getMonthValue() + (needMoth-1);

        int year = currentDate.getYear();

        if (nextTwoMonth > 12) {
            nextTwoMonth -= 12;
            year++;
        }

        LocalDate nextTwoMonthEnd = LocalDate.of(year, nextTwoMonth, 1)
                .with(TemporalAdjusters.lastDayOfMonth());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String nextTwoMonthEndStr = nextTwoMonthEnd.format(formatter);

        return nextTwoMonthEndStr;
    }

    /** @Author zhong
     * @Description //TODO 获取自定义格式数据
     * @Date 10:59 2024/5/21
     * @Param
     * @return
     **/
    public static String getAdaptDate(String dateStr,SimpleDateFormat format, SimpleDateFormat toFormat){
        String result;
        try {
            result = toFormat.format(format.parse(dateStr));
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        return result;
    }

    /**
     * 根据给定的yyyy-MM-dd格式的日期字符串，返回表示周几的整数（0代表周日，1代表周一，以此类推）
     *
     * @param dateString yyyy-MM-dd格式的日期字符串
     * @return 表示周几的整数（0代表周日，1代表周一，以此类推）
     * @throws IllegalArgumentException 如果日期字符串格式不正确
     */
    public static String getDayOfWeekAsInt(String dateString) throws IllegalArgumentException {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        try {
            LocalDate date = LocalDate.parse(dateString, formatter);
            DayOfWeek dayOfWeek = date.getDayOfWeek();
            int dayOfWeekNumber = dayOfWeek.getValue();
            if (dayOfWeekNumber == 7) { // 如果是周日就变成0
                dayOfWeekNumber = 0;
            }
            return dayOfWeekNumber + "";
        } catch (Exception e) {
            throw new IllegalArgumentException("日期字符串格式错误：" + e.getMessage());
        }
    }

    /**
     * 转为d/MMM/yyyy格式的字符串
     * @param time
     * @return
     */
    public static String getTravcoTime(LocalDateTime time) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return time.format(formatter);
    }

    /**
     * 比较输入时间与当前时间，如果当前时间大于比较时间则返回true
     * @param date
     * @return
     */
    public static boolean compareDate(String date) {
        // 定义日期时间格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // 将输入的字符串解析为 LocalDateTime 对象
        LocalDateTime inputDateTime = LocalDateTime.parse(date, formatter);
        // 获取当前时间
        LocalDateTime currentDateTime = LocalDateTime.now();
        boolean result = currentDateTime.isAfter(inputDateTime);
        return result;
    }

    /**
     * 计算当前时间与指定时间的小时差
     * @param dateTimeStr 日期时间字符串，例如 "2024-10-22 14:30:00"
     * @return 当前时间与指定时间的小时差
     */
    public static Integer getHoursDifference(String bookTimeStr,String dateTimeStr) {
        // 定义日期时间格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        try {
            bookTimeStr = bookTimeStr + " 24:00:00";
            LocalDateTime bookTime = LocalDateTime.parse(bookTimeStr, formatter);
            LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr, formatter);
            int min = dateTime.getMinute();

            // 计算两个时间之间的持续时间
            Duration duration = Duration.between(dateTime, bookTime);

            // 获取小时差
            return min > 0 ?(int) duration.toHours() + 1 : (int) duration.toHours();
        } catch (Exception e) {
            // 处理可能的解析错误
            e.printStackTrace();
            return null; // 如果发生错误，可以返回 null 或其他合适的值
        }
    }

    public static String[] convertTime(String timeStr) {
        // 定义输入的时间格式（GMT 格式）
        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // 解析输入时间字符串为 LocalDateTime（基于GMT的本地时间）
        LocalDateTime localDateTime = LocalDateTime.parse(timeStr, inputFormatter);

        // 将 LocalDateTime 转换为 ZonedDateTime（以 GMT 为基准的时间）
        ZonedDateTime gmtTime = localDateTime.atZone(ZoneId.of("GMT"));

        // 定义输出的时间格式
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");

        // 转换为北京时区时间
        ZonedDateTime beijingTime = gmtTime.withZoneSameInstant(ZoneId.of("Asia/Shanghai"));

        // 格式化输出结果
        String beijingTimeStr = beijingTime.format(outputFormatter);
        String targetTimeStr = gmtTime.format(DateTimeFormatter.ISO_INSTANT); // 格式化为 ISO 格式

        return new String[] { beijingTimeStr, targetTimeStr };
    }

    /**
     * 计算两个日期字符串之间的天数差
     * @param startDateStr 开始日期字符串，格式 yyyy-MM-dd
     * @param endDateStr 结束日期字符串，格式 yyyy-MM-dd
     * @return 天数差（endDate - startDate）
     * @throws IllegalArgumentException 如果日期格式无效
     */
    public static long getDaysBetweenDates(String startDateStr, String endDateStr) {
        try {
            LocalDate startDate = LocalDate.parse(startDateStr);
            LocalDate endDate = LocalDate.parse(endDateStr);

            return ChronoUnit.DAYS.between(startDate, endDate);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid date format. Please use yyyy-MM-dd format.");
        }
    }

    /**
     * 返回日期列表
     * @param startDate
     * @param num
     * @return
     */
    public static List<String> generateDateList(String startDate, int num) {
        List<String> dateList = new LinkedList<>();

        // 定义日期格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        try {
            // 解析起始日期
            LocalDate date = LocalDate.parse(startDate, formatter);

            // 生成从起始日期开始的连续num天日期
            for (int i = 0; i < num; i++) {
                dateList.add(date.format(formatter));
                date = date.plusDays(1); // 增加一天
            }

        } catch (Exception e) {
            // 处理日期格式错误等情况
            System.err.println("Invalid date format. Please use yyyy-MM-dd.");
            e.printStackTrace();
        }

        return dateList;
    }

    //获取day的时间
    public static LocalDateTime getDateTimeAfterDays(Integer day) {
        return LocalDateTime.now().plusDays(day);
    }

    //获取day的时间
    public static LocalDateTime getDateTimeAfterDaysOut(Integer day) {
        return LocalDateTime.now().plusDays(day).withNano(0);
    }

    public static void main(String[] args) {
//        Integer hour = getHoursDifference("2024-08-13 24:00:00","2024-08-12 20:01:00");
        String s[] = convertTime("2025-03-18 14:30:00");
        log.info(getDaysBetweenDates("2025-07-23","2025-07-25") + "");
    }
}
