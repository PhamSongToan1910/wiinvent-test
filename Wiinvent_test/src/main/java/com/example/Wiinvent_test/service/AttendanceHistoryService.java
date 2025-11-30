package com.example.Wiinvent_test.service;

import com.example.Wiinvent_test.entity.AttendanceHistory;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AttendanceHistoryService {
    void insertMultiAttendanceHistory(List<Long> userIds);

    void insertAttendanceHistory(Long userId);

    List<AttendanceHistory> getAttendanceHistory(Pageable pageable, Long userId);

    void updateAttendanceHistory(Long userId, Integer point);
}
