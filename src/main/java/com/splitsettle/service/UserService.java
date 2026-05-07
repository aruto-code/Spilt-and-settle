package com.splitsettle.service;

import com.splitsettle.dto.CreateGroupRequest;
import com.splitsettle.dto.CreateUserRequest;
import com.splitsettle.exception.BadRequestException;
import com.splitsettle.exception.ResourceNotFoundException;
import com.splitsettle.model.Group;
import com.splitsettle.model.User;
import com.splitsettle.repository.GroupRepository;
import com.splitsettle.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered: " + request.getEmail());
        }
        return userRepository.save(new User(request.getName(), request.getEmail()));
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
