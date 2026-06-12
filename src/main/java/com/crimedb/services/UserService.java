package com.crimedb.services;

import com.crimedb.models.User;
import com.crimedb.repositories.UserRepository;
import com.crimedb.security.PasswordHasher;
import com.crimedb.utils.ValidationUtil;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class UserService {
    private final UserRepository repository = new UserRepository();
    private final AuditService auditService = new AuditService();

    public List<User> findAll() throws SQLException {
        return repository.findAll();
    }

    public int createUser(String fullName, String username, String password, String role, String email) throws SQLException {
        ValidationUtil.requireText(fullName, "Full name");
        ValidationUtil.requireText(username, "Username");
        ValidationUtil.requireText(password, "Password");
        if (!ValidationUtil.isEmail(email)) throw new IllegalArgumentException("Invalid email format.");
        User user = new User();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setPasswordHash(PasswordHasher.hash(password));
        user.setRole(role);
        user.setEmail(email);
        user.setPhone("");
        user.setStatus("Active");
        user.setCreatedAt(LocalDateTime.now());
        int id = repository.save(user);
        auditService.log("ADD_USER", "USER", String.valueOf(id), username);
        return id;
    }

    public void setStatus(User user, String status) throws SQLException {
        user.setStatus(status);
        repository.update(user);
        auditService.log("UPDATE_USER_STATUS", "USER", String.valueOf(user.getUserId()), user.getUsername() + " -> " + status);
    }
}
