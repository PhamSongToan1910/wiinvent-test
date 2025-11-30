package com.example.Wiinvent_test.worker;

import com.example.Wiinvent_test.repository.UserRepository;
import com.example.Wiinvent_test.service.AttendanceHistoryService;
import lombok.AllArgsConstructor;
import org.redisson.api.RedissonClient;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class UserAttendanceRunner {

    private final UserRepository userRepository;
    private final AttendanceHistoryService attendanceHistoryService;
    private final RedissonClient redissonClient;
    private final String PREFIX = "lock_";

    @Scheduled(cron = "0 0 1 * * ?")
    private void markAttendance() {
        long cursor = 0;
        while(true) {
            List<Long> userIds = userRepository.getIds(PageRequest.of(0, 500), cursor);
            if(!userIds.isEmpty()) {
                attendanceHistoryService.insertMultiAttendanceHistory(userIds);
                cursor += userIds.get(userIds.size()-1);
            } else {
                break;
            }
        }
    }
}
