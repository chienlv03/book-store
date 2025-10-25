package com.chien.bookstore.repository;

import com.chien.bookstore.dto.UserResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserRepositoryImpl implements UserRepositoryCustom {
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public UserResponse findUserWithDetails(String userId) {
        String sql = """
                SELECT\s
                    u.id AS id,
                    u.first_name AS firstName,
                    u.last_name AS lastName,
                    u.email AS email,
                    u.role AS role,
                    u.enabled AS enabled,
                    p.phone_number AS phoneNumber,
                    p.date_of_birth AS dob,
                    p.avatar_url AS avatarPath,
                    CONCAT_WS(', ', a.commune, a.district, a.province) AS address
                FROM users u
                LEFT JOIN profile p ON u.id = p.user_id
                LEFT JOIN address a ON u.id = a.user_id
                WHERE u.id = :userId
                """;

        List<Object[]> result = entityManager.createNativeQuery(sql)
                .setParameter("userId", userId)
                .getResultList();

        if (result.isEmpty()) return null;

        Object[] row = result.get(0);

        return UserResponse.builder()
                .id((String) row[0])
                .firstName((String) row[1])
                .lastName((String) row[2])
                .email((String) row[3])
                .role((String) row[4])
                .enabled(row[5] != null && (Boolean) row[5])
                .phoneNumber((String) row[6])
                .dob((String) row[7])
                .avatarUrl((String) row[8])
                .address((String) row[9])
                .build();
    }
}
