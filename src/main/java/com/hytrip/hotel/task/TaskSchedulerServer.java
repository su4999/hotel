package com.hytrip.hotel.task;

import com.hytrip.hotel.task.info.DubailinkRoomTask;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.Executor;

/**
 * @Author: zhong
 * @CreateTime: 2025-01-23  16:26
 * @Description: TODO
 * @Version: 1.0
 */
@Service
public class TaskSchedulerServer {

    @Qualifier("customTaskScheduler")
    @Autowired
    private Executor customTaskScheduler; // 注入线程池

    @Value("${dubailink.taskNum:5}")
    private Integer taskNum;


    @Autowired
    private DubailinkRoomTask DubailinkRoomTask;

    @PostConstruct
    public void startTasks() {
        // 假设我们想启动 10 个并行任务
        for (int i = 0; i < taskNum; i++) {
            final int taskId = i + 1; // 任务ID
            customTaskScheduler.execute(() -> {
//                DubailinkRoomTask.process(taskId);  // 启动每个任务
//                DubailinkRoomTask.processList(taskId);  // 启动每个任务
                DubailinkRoomTask.processListByMy(taskId);
            });
        }
    }

//    @PostConstruct
//    public void startTasks() {
//        // 假设我们想启动 10 个并行任务
//        for (int i = 0; i < taskNum; i++) {
//            final int taskId = i + 1; // 任务ID
//            customTaskScheduler.execute(() -> {
//                    DubailinkRoomTask.processHotel(taskId);  // 启动每个任务
//            });
//        }
//    }
}

