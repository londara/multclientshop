package com.flowershop.staff.repository;

import com.flowershop.common.ApiException;
import com.flowershop.staff.entity.AdminUser;
import com.flowershop.staff.entity.RoleName;
import org.springframework.data.jpa.repository.*;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AdminUserRepository extends JpaRepository<AdminUser, Long> {

    Optional<AdminUser> findByEmailIgnoreCase(String email);

    Optional<AdminUser> findFirstByRoleName(RoleName role);

    List<AdminUser> findByRoleNameOrderById(RoleName role);

    Optional<AdminUser> findByIdAndRoleName(long id, RoleName role);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, long id);

    boolean existsByEmailIgnoreCase(String email);

    /** A direct update, so a login does not count as a change of the account. */
    @Modifying
    @Query("update AdminUser u set u.lastLoginAt = :now where u.id = :id")
    void saveLogin(long id, Instant now);

    default AdminUser get(long id) {
        return findById(id).orElseThrow(() -> ApiException.notFound("គណនី"));
    }
}
