package com.finance.repository;

import com.finance.entity.User;
import com.finance.entity.enums.Role;
import com.finance.entity.enums.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface UserRepository extends JpaRepository<User, Long> {


    Optional<User> findByEmail(String email);


    boolean existsByEmail(String email);


    Page<User> findByRole(Role role, Pageable pageable);


    Page<User> findByStatus(UserStatus status, Pageable pageable);


    Page<User> findByRoleAndStatus(Role role, UserStatus status, Pageable pageable);
}
