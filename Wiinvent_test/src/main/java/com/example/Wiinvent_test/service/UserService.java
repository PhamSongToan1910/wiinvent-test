package com.example.Wiinvent_test.service;

import com.example.Wiinvent_test.entity.User;
import com.example.Wiinvent_test.request.InsertUserRequest;
import com.example.Wiinvent_test.response.GetAttendanceHistoryResponse;
import com.example.Wiinvent_test.response.GetUserInfoResponse;

public interface UserService {
    User insertUser(InsertUserRequest request);

    GetUserInfoResponse getUserInfo(Long id);

    Integer updatePointUser(Long id);

    GetAttendanceHistoryResponse getAttendanceHistory(Long id);
}
