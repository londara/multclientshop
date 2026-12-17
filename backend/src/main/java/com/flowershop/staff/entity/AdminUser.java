package com.flowershop.staff.entity;

import com.flowershop.audit.Audited;
import jakarta.persistence.*;
import java.time.Instant;

/** A person who can log in to the admin pages: the one admin, or a staff member. */
@Entity
@Table(name = "admin_users")
public class AdminUser extends Audited {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Role role;
    private String fullName;
    private String email;
    private String passwordHash;
    private String avatarPath;
    private int tokenVersion = 1;
    @Column(name = "is_active")
    private boolean active = true;
    private Instant lastLoginAt;

    protected AdminUser() {}           // JPA needs an empty constructor

    public AdminUser(String fullName, String email, String passwordHash, Role role) {
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public void changePassword(String newHash) {
        passwordHash = newHash;
        tokenVersion++;                // every token made before now stops working
    }

    /** Returns true if the email changed. The person must then log in again. */
    public boolean changeProfile(String newName, String newEmail) {
        fullName = newName;
        if (email.equalsIgnoreCase(newEmail)) return false;
        email = newEmail;
        tokenVersion++;
        return true;
    }

    /** A stopped account is logged out now and cannot log in. */
    public void changeActive(boolean newActive) {
        if (active && !newActive) tokenVersion++;
        active = newActive;
    }

    public void changeAvatar(String path) {
        avatarPath = path;
    }

    public Long getId() { return id; }
    public Role getRole() { return role; }
    public boolean isActive() { return active; }
    public Instant getLastLoginAt() { return lastLoginAt; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getAvatarPath() { return avatarPath; }
    public int getTokenVersion() { return tokenVersion; }
}
