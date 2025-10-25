package com.chien.bookstore.mapper;

import com.chien.bookstore.dto.AddressRequest;
import com.chien.bookstore.dto.AddressResponse;
import com.chien.bookstore.model.Address;

public class AddressMapper {

    private AddressMapper() {}

    public static Address toEntity(AddressRequest request) {
        if (request == null) return null;

        return Address.builder()
                .userId(request.getUserId())
                .province(request.getProvince())
                .district(request.getDistrict())
                .commune(request.getCommune())
                .build();
    }

    public static AddressResponse toResponse(Address address) {
        String fullAddress = address.getFullAddress();
        return AddressResponse.builder()
                .id(address.getId())
                .userId(address.getUserId())
                .fullAddress(fullAddress)
                .createdAt(address.getCreatedAt() != null ? address.getCreatedAt().toString() : null)
                .updatedAt(address.getUpdatedAt() != null ? address.getUpdatedAt().toString() : null)
                .build();
    }
}
