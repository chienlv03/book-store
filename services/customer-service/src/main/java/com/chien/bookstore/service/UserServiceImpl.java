package com.chien.bookstore.service;

import com.chien.bookstore.dto.UserRequest;
import com.chien.bookstore.dto.UserResponse;
import com.chien.bookstore.mapper.UserMapper;
import com.chien.bookstore.model.User;
import com.chien.bookstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public User createUser(UserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email đã tồn tại!");
        }

        User user = UserMapper.toEntity(request);
        return userRepository.save(user);
    }

    @Override
    public UserResponse getUserWithDetails(String userId) {
        UserResponse userResponse = userRepository.findUserWithDetails(userId);

        if (userResponse == null) {
            throw new RuntimeException("Không tìm thấy user có ID: " + userId);
        }

        return userResponse;
    }
}
