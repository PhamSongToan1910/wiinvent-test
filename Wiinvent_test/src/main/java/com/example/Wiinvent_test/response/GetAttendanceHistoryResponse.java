package com.example.Wiinvent_test.response;

import com.example.Wiinvent_test.entity.AttendanceHistory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetAttendanceHistoryResponse {
    private long userId;
    private Map<String, Integer> attendanceHistory;
}
