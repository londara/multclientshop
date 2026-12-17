package com.flowershop.staff.service;

import com.flowershop.common.ApiException;
import com.flowershop.staff.dto.CreateStaffRequest;
import com.flowershop.staff.dto.StaffPasswordRequest;
import com.flowershop.staff.dto.StaffResponse;
import com.flowershop.staff.dto.UpdateStaffRequest;
import com.flowershop.staff.entity.AdminUser;
import com.flowershop.staff.entity.RoleName;
import com.flowershop.staff.repository.AdminUserRepository;
import com.flowershop.staff.repository.RoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** Staff accounts. Only the admin can use this. The admin account itself is never changed here. */
@Service
public class StaffService {
    private final AdminUserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;

    public StaffService(AdminUserRepository users, RoleRepository roles, PasswordEncoder encoder) {
        this.users = users;
        this.roles = roles;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> findAll() {
        return users.findByRoleNameOrderById(RoleName.STAFF).stream().map(StaffResponse::of).toList();
    }

    @Transactional
    public StaffResponse add(CreateStaffRequest req) {
        String email = req.email().strip();
        if (users.existsByEmailIgnoreCase(email)) throw emailUsed();
        var user = new AdminUser(req.fullName().strip(), email, encoder.encode(req.password()),
                roles.get(RoleName.STAFF));
        return StaffResponse.of(users.save(user));
    }

    @Transactional
    public StaffResponse update(long id, UpdateStaffRequest req) {
        AdminUser user = findStaff(id);
        String email = req.email().strip();
        if (users.existsByEmailIgnoreCaseAndIdNot(email, id)) throw emailUsed();
        user.changeProfile(req.fullName().strip(), email);
        user.changeActive(req.active());
        users.flush();          // sets the change date and author
        return StaffResponse.of(user);
    }

    @Transactional
    public void changePassword(long id, StaffPasswordRequest req) {
        findStaff(id).changePassword(encoder.encode(req.newPassword()));
    }

    private AdminUser findStaff(long id) {
        return users.findByIdAndRoleName(id, RoleName.STAFF).orElseThrow(() -> ApiException.notFound("បុគ្គលិក"));
    }

    public static ApiException emailUsed() {
        return ApiException.conflict("EMAIL_USED", "អ៊ីមែលនេះមានគេប្រើរួចហើយ");
    }
}
