package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.co.chapp.money.entity.Permission;

import java.util.Optional;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
    Optional<Permission> findByName(String name);
}

