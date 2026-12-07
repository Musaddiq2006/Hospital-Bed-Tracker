package com.lamu.hbms.repository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lamu.hbms.model.Role;
import com.lamu.hbms.model.User;

public interface UserRepo extends JpaRepository<User,Long> {
    Optional<User> findByLoginId(String loginId);
    List<User> findByRole(Role role);
}
