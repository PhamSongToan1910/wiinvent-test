package com.example.Wiinvent_test.util;

import lombok.AllArgsConstructor;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class DistributedLockService {
    private final RedissonClient redisson;


}
