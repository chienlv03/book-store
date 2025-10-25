package com.chien.bookstore.controller;

import com.chien.bookstore.dto.UserRequest;
import com.chien.bookstore.dto.UserResponse;
import com.chien.bookstore.model.User;
import com.chien.bookstore.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody UserRequest request) {
        User user = userService.createUser(request);
        return ResponseEntity.ok("Tạo người dùng thành công với ID: " + user.getId());
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<UserResponse> getUserDetails(@PathVariable("id") String id) {
        return ResponseEntity.ok(userService.getUserWithDetails(id));
    }

}


