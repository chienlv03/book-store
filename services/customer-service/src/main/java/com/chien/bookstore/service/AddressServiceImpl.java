package com.chien.bookstore.service;

import com.chien.bookstore.dto.AddressRequest;
import com.chien.bookstore.dto.AddressResponse;
import com.chien.bookstore.mapper.AddressMapper;
import com.chien.bookstore.model.Address;
import com.chien.bookstore.repository.AddressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;

    @Override
    public void createAddress(AddressRequest addressRequest) {
        Address address = Address.builder()
                .userId(addressRequest.getUserId())
                .province(addressRequest.getProvince())
                .district(addressRequest.getDistrict())
                .commune(addressRequest.getCommune())
                .build();

        addressRepository.save(address);
    }

    @Override
    public AddressResponse updateAddress(AddressRequest request) {
        Address address = addressRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy địa chỉ của user: " + request.getUserId()));

        if (request.getProvince() != null) address.setProvince(request.getProvince());
        if (request.getDistrict() != null) address.setDistrict(request.getDistrict());
        if (request.getCommune() != null) address.setCommune(request.getCommune());

        Address updated = addressRepository.save(address);
        return AddressMapper.toResponse(updated);
    }
}
