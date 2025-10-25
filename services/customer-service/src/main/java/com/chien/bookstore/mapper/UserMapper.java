package com.chien.bookstore.mapper;

import com.chien.bookstore.dto.UserRequest;
import com.chien.bookstore.dto.UserResponse;
import com.chien.bookstore.model.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class UserMapper {

    /**
     * Chuyển thông tin người dùng từ JWT claims (Keycloak) sang User entity.
     */
    public User fromTokenAttributes(Map<String, Object> attributes) {
        User user = new User();

        user.setId(getValue(attributes, "sub"));
        user.setEmail(getValue(attributes, "email"));
        user.setFirstName(getValue(attributes, "given_name", "nickname"));
        user.setLastName(getValue(attributes, "family_name"));

        // Lấy roles từ claim realm_access.roles nếu có
        Object realmAccess = attributes.get("realm_access");
        if (realmAccess instanceof List<?>) {
            user.setRole(String.join(",", ((List<?>) realmAccess).stream().map(Object::toString).toList()));
        }


        return user;
    }

    public static User toEntity(UserRequest request) {
        if (request == null) return null;

        return User.builder()
                .id(UUID.randomUUID().toString())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .role(request.getRole())
                .enabled(request.getEnabled())
                .build();
    }

    // ======================== Helper methods ========================

    private String getValue(Map<String, Object> attributes, String... keys) {
        for (String key : keys) {
            if (attributes.containsKey(key)) {
                Object value = attributes.get(key);
                return value != null ? value.toString() : null;
            }
        }
        return null;
    }
}
