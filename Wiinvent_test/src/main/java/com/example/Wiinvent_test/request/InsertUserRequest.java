package com.example.Wiinvent_test.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InsertUserRequest {
    private String username;

    private String password;

    private String firstName;

    private String lastName;
}
