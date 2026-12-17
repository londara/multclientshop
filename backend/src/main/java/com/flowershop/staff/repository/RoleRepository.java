package com.flowershop.staff.repository;

import com.flowershop.staff.entity.Role;
import com.flowershop.staff.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Short> {

    Optional<Role> findByName(RoleName name);

    /** The roles are added by V2__add_roles.sql, so they always exist. */
    default Role get(RoleName name) {
        return findByName(name).orElseThrow(() -> new IllegalStateException("Missing role " + name));
    }
}
