package com.chien.bookstore.repository;

import com.chien.bookstore.dto.UserResponse;

public interface UserRepositoryCustom {
    UserResponse findUserWithDetails(String userId);
}
