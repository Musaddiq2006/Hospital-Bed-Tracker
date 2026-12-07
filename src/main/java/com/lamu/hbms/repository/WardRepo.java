package com.lamu.hbms.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lamu.hbms.model.Ward;

public interface WardRepo extends JpaRepository<Ward, Long> {
    Optional<Ward> findByNameIgnoreCase(String name);
}