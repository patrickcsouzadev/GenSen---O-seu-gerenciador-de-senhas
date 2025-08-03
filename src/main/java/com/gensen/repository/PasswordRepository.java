package com.gensen.repository;

import com.gensen.entity.Password;
import com.gensen.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PasswordRepository extends JpaRepository<Password, Long> {
    List<Password> findByUserOrderByCreatedAtDesc(User user);
    List<Password> findBySiteNameContainingIgnoreCaseAndUser(String siteName, User user);
}