package com.example.Wiinvent_test.repository;

import com.example.Wiinvent_test.entity.AttendanceHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AttendanceHisrotyRepository extends JpaRepository<AttendanceHistory, Long> {

    @Query(value = "select a from AttendanceHistory a where a.user.id = :id and a.date = :date")
    AttendanceHistory findAttendanceHistoryByUserIdAndDate(long id, String date);

    @Query(value = "select a from AttendanceHistory a where a.user.id = :id order by a.id ASC")
    List<AttendanceHistory> getAttendanceHistoryByUserIdAndDate(Pageable pageable, long id);
}
