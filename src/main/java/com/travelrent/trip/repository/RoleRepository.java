package com.travelrent.trip.repository;

import com.travelrent.trip.entity.Role;
import com.travelrent.trip.enums.RoleName;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
