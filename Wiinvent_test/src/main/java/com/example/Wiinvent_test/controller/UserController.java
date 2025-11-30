package com.example.Wiinvent_test.controller;

import com.example.Wiinvent_test.entity.User;
import com.example.Wiinvent_test.request.InsertUserRequest;
import com.example.Wiinvent_test.response.GetAttendanceHistoryResponse;
import com.example.Wiinvent_test.response.GetUserInfoResponse;
import com.example.Wiinvent_test.service.AttendanceHistoryService;
import com.example.Wiinvent_test.service.UserService;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RequestMapping("/api/v1/user")
@RestController
@AllArgsConstructor
public class UserController {

    private final UserService userService;
    private final AttendanceHistoryService attendanceHistoryService;
    private final ModelMapper modelMapper;

    @PostMapping("")
    public ResponseEntity<GetUserInfoResponse> create(@RequestBody InsertUserRequest request) {
        User user = userService.insertUser(request);
        if(Objects.nonNull(user.getId())) {
            attendanceHistoryService.insertAttendanceHistory(user.getId());
            return ResponseEntity.ok(modelMapper.map(user, GetUserInfoResponse.class));
        }
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("")
    public ResponseEntity<GetUserInfoResponse> getUserInfo(@RequestParam("user_id") long userId) {
        GetUserInfoResponse user = userService.getUserInfo(userId);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/attendance")
    public ResponseEntity<?> attendance(@RequestParam("user_id") long userId) {
        Integer result = userService.updatePointUser(userId);
        if(Objects.nonNull(result)) {
            attendanceHistoryService.updateAttendanceHistory(userId, result);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("/get-attendance-history")
    public ResponseEntity<GetAttendanceHistoryResponse> getAttendanceHistory(@RequestParam("user_id") Long userId) {
        return ResponseEntity.ok(userService.getAttendanceHistory(userId));
    }
}
