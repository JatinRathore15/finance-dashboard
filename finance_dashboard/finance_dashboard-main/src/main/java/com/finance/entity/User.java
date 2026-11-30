package com.finance.entity;

import com.finance.entity.enums.Role;
import com.finance.entity.enums.UserStatus;
import lombok.*;

import org.springframework.data.annotation.CreatedDate;

import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }
    /**
     * Full display name of the user.
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * Unique email used for login.
     */
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /**
     * BCrypt-hashed password.
     * Never stored or returned as plain text.
     */
    @Column(nullable = false)
    private String password;

    /**
     * Access role — determines what the user can see/do.
     * Stored as a string column for readability in DB.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /**
     * Account lifecycle state.
     * INACTIVE users are blocked at the authentication layer.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * All financial records created by this user.
     * LAZY loaded — not fetched unless explicitly accessed.
     */
    @OneToMany(mappedBy = "createdBy", fetch = FetchType.LAZY)
    private List<FinancialRecord> financialRecords;
}