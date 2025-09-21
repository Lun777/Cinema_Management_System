package com.example.backend.repository;

import com.example.backend.model.UserData;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserDataRepository extends JpaRepository<UserData, Integer> {
    UserData findByPhone(String phone);
}
