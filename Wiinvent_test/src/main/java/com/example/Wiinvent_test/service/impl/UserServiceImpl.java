package com.example.Wiinvent_test.service.impl;

import com.example.Wiinvent_test.entity.User;
import com.example.Wiinvent_test.repository.UserRepository;
import com.example.Wiinvent_test.request.InsertUserRequest;
import com.example.Wiinvent_test.response.GetAttendanceHistoryResponse;
import com.example.Wiinvent_test.response.GetUserInfoResponse;
import com.example.Wiinvent_test.service.UserService;
import com.example.Wiinvent_test.util.Constant;
import com.example.Wiinvent_test.util.DateTimeUtils;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.redisson.api.RList;
import org.redisson.api.RLock;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final RedissonClient redisson;
    private final String PREFIX = "lock_user";

    @Override
    @Transactional
    public User insertUser(InsertUserRequest request) {
        User findUserByUsername = userRepository.findByUsername(request.getUsername());
        if (Objects.isNull(findUserByUsername)) {
            User user = modelMapper.map(request, User.class);
            user.setPoint(0);
            LocalTime now = LocalTime.now();

            boolean inMorning = now.isAfter(LocalTime.of(8, 0)) && now.isBefore(LocalTime.of(10, 1));
            boolean inEvening = now.isAfter(LocalTime.of(18, 0)) && now.isBefore(LocalTime.of(20, 1));

            if (inMorning || inEvening) {
                user.setPoint(1);
            }
            user.setCreatedBy(user.getUsername());

            User userSaved = userRepository.save(user);

            //add user info to list cache
            RMap<Long, User> userCached = redisson.getMap("user_info");
            userCached.put(userSaved.getId(), userSaved);

            return userSaved;
        }
        throw new EntityExistsException("User with username " + request.getUsername() + " already exists");
    }

    @Override
    public GetUserInfoResponse getUserInfo(Long id) {
        RMap<Long, User> userCached = redisson.getMap("user_info");
        User user = userCached.get(id);
        if (Objects.nonNull(user)) {
            return modelMapper.map(user, GetUserInfoResponse.class);
        }
        Optional<User> findUserById = userRepository.findById(id);
        if (findUserById.isPresent()) {
            return modelMapper.map(findUserById.get(), GetUserInfoResponse.class);
        }
        throw new EntityNotFoundException("User with id " + id + " not found");
    }

    @Override
    @Transactional
    public Integer updatePointUser(Long id) {
        LocalTime now = LocalTime.now();

        boolean inMorning = !now.isBefore(LocalTime.of(8, 0)) && now.isBefore(LocalTime.of(10, 1));
        boolean inEvening = !now.isBefore(LocalTime.of(18, 0)) && now.isBefore(LocalTime.of(20, 1));

        if (!inMorning && !inEvening) {
            return null;
        }

        String key = PREFIX + "_" + id;
        RLock lock = redisson.getLock(key);

        boolean locked = false;

        try {
            locked = lock.tryLock(10, 60, TimeUnit.SECONDS);
            if (!locked) {
                return null;
            }

            RMap<Long, User> userCache = redisson.getMap("user_info");
            RMap<Long, Map<String, Integer>> attendanceCache = redisson.getMap("user_attendance");

            User user = userCache.get(id);
            User userDb = userRepository.findById(id).orElse(null);

            if (user == null || userDb == null) {
                throw new EntityNotFoundException("User with id " + id + " not found");
            }

            Map<String, Integer> attendance = attendanceCache.get(id);
            if(attendance == null) {
                attendance = new HashMap<>();
            }
            String today = DateTimeUtils.getCurrentDateTime(new Date());

            if (attendance.containsKey(today)) {
                return null;
            }

            int numberOfAttendance = attendance.size() + 1;
            int point = Constant.mapPoint.get(numberOfAttendance);

            // Update user cached
            user.setPoint(user.getPoint() + point);
            userCache.put(id, user);

            // Update attendance cached
            attendance.put(today, point);
            attendanceCache.put(id, attendance);

            // Update DB
            userDb.setPoint(user.getPoint());
            userRepository.save(userDb);

            return point;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } finally {
            if (locked) {
                lock.unlock();
            }
        }
    }

    @Override
    public GetAttendanceHistoryResponse getAttendanceHistory(Long id) {
        GetAttendanceHistoryResponse getAttendanceHistoryResponse = new GetAttendanceHistoryResponse();
        RMap<Long, Map<String, Integer>> attendanceCache = redisson.getMap("user_attendance");
        Map<String, Integer> attendance = attendanceCache.get(id);
        getAttendanceHistoryResponse.setUserId(id);
        getAttendanceHistoryResponse.setAttendanceHistory(attendance);
        return getAttendanceHistoryResponse;
    }


}
