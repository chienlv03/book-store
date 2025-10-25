package com.chien.bookstore.repository;

import com.chien.bookstore.model.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Integer> {
    boolean existsByUserId(String userId);

    Optional<Profile> findByUserId(String userId);

    @Query(value = "SELECT * FROM profile WHERE user_id = :userId", nativeQuery = true)
    Profile findProfileByUserId(@Param("userId") String userId);
}
