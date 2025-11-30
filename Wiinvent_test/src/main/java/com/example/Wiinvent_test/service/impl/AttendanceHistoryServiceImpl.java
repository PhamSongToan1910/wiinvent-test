package com.example.Wiinvent_test.service.impl;

import com.example.Wiinvent_test.entity.AttendanceHistory;
import com.example.Wiinvent_test.entity.User;
import com.example.Wiinvent_test.repository.AttendanceHisrotyRepository;
import com.example.Wiinvent_test.repository.UserRepository;
import com.example.Wiinvent_test.service.AttendanceHistoryService;
import com.example.Wiinvent_test.util.DateTimeUtils;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.redisson.RedissonMap;
import org.redisson.api.RLock;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@AllArgsConstructor
public class AttendanceHistoryServiceImpl implements AttendanceHistoryService {

    private final ModelMapper modelMapper;
    private final AttendanceHisrotyRepository attendanceHisrotyRepository;
    private final UserRepository userRepository;
    private final RedissonClient redisson;
    private final String PREFIX = "lock_attendance_";

    @Override
    @Transactional
    public void insertMultiAttendanceHistory (List<Long> userIds) {
        List<AttendanceHistory> histories = userIds.stream()
                .map(id -> {
                    String key = PREFIX + DateTimeUtils.getCurrentDateTime(new Date()) + "_" + id;
                    RLock lock = redisson.getLock(key);
                    boolean locked;
                    try {
                        locked = lock.tryLock(10, 60, TimeUnit.SECONDS);
                        if (!locked) {
                            return null;
                        }
                        Optional<User> user = userRepository.findById(id);
                        AttendanceHistory attendanceHistory = attendanceHisrotyRepository.findAttendanceHistoryByUserIdAndDate(id, DateTimeUtils.getCurrentDateTime(new Date()));
                        if (user.isEmpty() || Objects.nonNull(attendanceHistory))
                            return null;
                        AttendanceHistory history = new AttendanceHistory();
                        history.setUser(user.get());
                        history.setDate(DateTimeUtils.getCurrentDateTime(new Date()));
                        history.setPoint(0);
                        history.setAttendance(false);
                        return history;
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    } finally {
                        lock.unlock();
                    }
                })
                .filter(Objects::nonNull)
                .toList();
        attendanceHisrotyRepository.saveAll(histories);
    }

    @Override
    @Transactional
    public void insertAttendanceHistory(Long userId) {
        String date = DateTimeUtils.getCurrentDateTime(new Date());
        String key = PREFIX + date + "_" + userId;
        RLock lock = redisson.getLock(key);
        boolean locked;
        try {
            locked = lock.tryLock(10, 60, TimeUnit.SECONDS);
            if (!locked) {
                return;
            }
            Optional<User> user = userRepository.findById(userId);
            AttendanceHistory checkHistory = attendanceHisrotyRepository.findAttendanceHistoryByUserIdAndDate(userId, date);
            if (user.isPresent() && Objects.isNull(checkHistory)) {
                AttendanceHistory history = new AttendanceHistory();
                history.setUser(user.get());
                history.setDate(DateTimeUtils.getCurrentDateTime(new Date()));
                history.setAttendance(false);
                history.setPoint(0);

                LocalTime now = LocalTime.now();

                boolean inMorning = now.isAfter(LocalTime.of(8, 0)) && now.isBefore(LocalTime.of(10, 1));
                boolean inEvening = now.isAfter(LocalTime.of(18, 0)) && now.isBefore(LocalTime.of(23, 1));

                if (inMorning || inEvening) {
                    history.setAttendance(true);
                    history.setPoint(1);

                    //add date attendance to map if success attend
                    RMap<Long, Map<String, Integer>> map = redisson.getMap("user_attendance");
                    Map<String, Integer> mapDatePoint = map.get(userId);
                    if(mapDatePoint == null) {
                        mapDatePoint = new HashMap<>();
                    }
                    mapDatePoint.put(date, history.getPoint());
                    map.put(userId, mapDatePoint);
                }

                history.setCreatedBy(history.getUser().getUsername());
                attendanceHisrotyRepository.save(history);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<AttendanceHistory> getAttendanceHistory(Pageable pageable, Long userId) {
        return attendanceHisrotyRepository.getAttendanceHistoryByUserIdAndDate(pageable, userId);
    }

    @Override
    public void updateAttendanceHistory(Long userId, Integer point) {
        String date = DateTimeUtils.getCurrentDateTime(new Date());
        AttendanceHistory checkHistory = attendanceHisrotyRepository.findAttendanceHistoryByUserIdAndDate(userId, date);
        if(checkHistory != null) {
            checkHistory.setAttendance(true);
            checkHistory.setPoint(point);
            attendanceHisrotyRepository.save(checkHistory);
        }
    }


}
