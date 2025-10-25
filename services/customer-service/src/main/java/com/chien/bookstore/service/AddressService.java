package com.chien.bookstore.service;

import com.chien.bookstore.dto.AddressRequest;
import com.chien.bookstore.dto.AddressResponse;

public interface AddressService {
    void createAddress(AddressRequest addressRequest);

    AddressResponse updateAddress(AddressRequest request);
}
