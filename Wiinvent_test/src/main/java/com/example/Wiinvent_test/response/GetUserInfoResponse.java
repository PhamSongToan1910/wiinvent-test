package com.example.Wiinvent_test.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetUserInfoResponse {
    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private int point;
}
