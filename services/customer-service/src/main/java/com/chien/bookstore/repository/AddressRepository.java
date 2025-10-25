package com.chien.bookstore.repository;

import com.chien.bookstore.model.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Integer> {
    Optional<Address> findByUserId(String userId);
}
