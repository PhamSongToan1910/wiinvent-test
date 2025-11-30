package com.example.Wiinvent_test.repository;

import com.example.Wiinvent_test.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);

    @Query(value = "select u.id from User u where u.id >= :id and u.isDeleted = false order by u.id ASC")
    List<Long> getIds(Pageable pageable, long id);
}
