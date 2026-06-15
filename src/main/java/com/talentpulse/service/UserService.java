package com.talentpulse.service;

import java.util.List;

import com.talentpulse.entity.Role;
import com.talentpulse.entity.User;
import com.talentpulse.entity.UserStatus;

public interface UserService {

    List<User> findAll();

    User findById(Long id);

    User updateStatus(Long id, UserStatus status);

    List<User> findByRole(Role role);
}
