package com.example.Wiinvent_test.controller;

import com.example.Wiinvent_test.entity.AttendanceHistory;
import com.example.Wiinvent_test.response.GetAttendanceResponse;
import com.example.Wiinvent_test.service.AttendanceHistoryService;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequestMapping("/api/v1/attendance_history")
@RestController
@AllArgsConstructor
public class AttendanceHistoryController {

    private final AttendanceHistoryService attendanceHistoryService;
    private final ModelMapper modelMapper;

    @GetMapping("")
    public ResponseEntity<List<GetAttendanceResponse>> getAttendanceHistory(@PageableDefault Pageable pageable, @RequestParam("user_id") long userId) {
        List<AttendanceHistory> listAttendanceHistory = attendanceHistoryService.getAttendanceHistory(pageable, userId);
        return ResponseEntity.ok(listAttendanceHistory.stream().map(attendanceHistory -> {
            GetAttendanceResponse response = modelMapper.map(attendanceHistory, GetAttendanceResponse.class);
            response.setUserId(userId);
            return response;
        }).toList());
    }
}
