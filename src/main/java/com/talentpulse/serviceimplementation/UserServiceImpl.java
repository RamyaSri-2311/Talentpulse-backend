package com.talentpulse.serviceimplementation;

import com.talentpulse.common.ResourceNotFoundException;
import com.talentpulse.entity.Role;
import com.talentpulse.entity.User;
import com.talentpulse.entity.UserStatus;
import com.talentpulse.repository.UserRepository;
import com.talentpulse.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    @Override
    public User updateStatus(Long id, UserStatus status) {
        User user = findById(id);
        user.setStatus(status);
        return userRepository.save(user);
    }

    @Override
    public List<User> findByRole(Role role) {
        return userRepository.findByRole(role);
    }
}
