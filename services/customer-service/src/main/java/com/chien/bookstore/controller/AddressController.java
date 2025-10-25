package com.chien.bookstore.controller;

import com.chien.bookstore.dto.AddressRequest;
import com.chien.bookstore.dto.AddressResponse;
import com.chien.bookstore.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/address")
public class AddressController {

    private final AddressService addressService;

    @PostMapping
    public void createAddress(@RequestBody AddressRequest addressRequest) {
        addressService.createAddress(addressRequest);
    }

    @PutMapping("/update")
    public ResponseEntity<AddressResponse> updateAddress(@RequestBody AddressRequest request) {
        return ResponseEntity.ok(addressService.updateAddress(request));
    }

}
