package com.example.Wiinvent_test.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetAttendanceResponse {
    private Long userId;
    private String date;
    private int point;
    private boolean isAttendance;
}
