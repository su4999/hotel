package com.hytrip.hotel.util;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Author: zhong
 * @CreateTime: 2024-11-11  18:53
 * @Description: TODO 通用工具
 * @Version: 1.0
 */
@Slf4j
public class CommonUtil {

    /**
     * 查找子串第一次出现的位置，并返回剩余字符串
     * @param source 源字符串
     * @param target 要查找的子串
     * @return 剩余字符串（如果未找到返回null）
     */
    public static String findAndReturnRemaining(String source, String target) {
        int index = source.indexOf(target);
        if (index != -1) {
            return source.substring(index + target.length());
        }
        return null;
    }

    /**
     * 清洗字符串，去除指定的特殊字符
     * @param input 原始字符串
     * @return 清洗后的字符串
     */
    public static String cleanString(String input) {
        if (input == null) {
            return null;
        }

        // 使用正则表达式匹配要移除的所有特殊字符
        // 这里包括: , - _ . / \ | 等
        Pattern pattern = Pattern.compile("[,./_\\\\|\\-]");

        // 替换所有匹配的特殊字符为空字符串
        return pattern.matcher(input).replaceAll("");
    }

    //获取字符串中的数字并转为Integer类型
    public static Integer extractNumber(String text) {
        // 定义正则表达式来匹配包含逗号的金额数字部分
        Pattern pattern = Pattern.compile("\\d{1,3}(,\\d{3})*");
        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            // 提取并清理掉逗号，再转为Integer
            String numberStr = matcher.group().replace(",", "");
            return Integer.parseInt(numberStr);
        }

        // 如果没有找到匹配的数字，返回null
        return 0;
    }

    public static void deleteRecursively(Path path) {
        try {
            if (Files.notExists(path)) {
                System.out.println("Path does not exist: " + path);
                return;
            }

            Files.walkFileTree(path, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Files.delete(file); // 删除文件
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                    Files.delete(dir); // 删除空目录
                    return FileVisitResult.CONTINUE;
                }
            });
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    public static List<List<String>> partitionHotelCodes(Integer hotelNo,List<String> hotelCodes) {
        List<List<String>> partitionedCodes = new ArrayList<>();

        // 如果 hotelNo 小于等于 0，返回空集合
        if (hotelNo <= 0) {
            return partitionedCodes;
        }

        // 划分酒店代码，每个子列表包含 hotelNo 个元素
        for (int i = 0; i < hotelCodes.size(); i += hotelNo) {
            List<String> partition = new ArrayList<>();
            for (int j = i; j < i + hotelNo && j < hotelCodes.size(); j++) {
                partition.add(hotelCodes.get(j));
            }
            partitionedCodes.add(partition);
        }

        return partitionedCodes;
    }

    public static void main(String[] args) {
        Integer data = extractNumber("總額（連稅及附加費）：HK$1,783");
        log.info(data.toString());
    }
}
