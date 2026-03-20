package com.fooddelivery.repository;

import com.fooddelivery.entity.UserEntity;
import com.fooddelivery.entity.UserRole;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByEmailAndDeletedFalse(String email);

    Optional<UserEntity> findByIdAndDeletedFalse(Long id);

    boolean existsByIdAndRoleAndDeletedFalse(Long id, UserRole role);

    boolean existsByEmailAndDeletedFalse(String email);
}
