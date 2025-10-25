package com.chien.bookstore.service;

import com.chien.bookstore.dto.UserRequest;
import com.chien.bookstore.dto.UserResponse;
import com.chien.bookstore.model.User;

import java.util.List;

public interface UserService {

    User createUser(UserRequest request);

    UserResponse getUserWithDetails(String userId);
}
