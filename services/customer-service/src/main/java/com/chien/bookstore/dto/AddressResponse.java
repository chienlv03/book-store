package com.chien.bookstore.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class AddressResponse {
    private Integer id;
    private String userId;
    private String fullAddress;
    private String createdAt;
    private String updatedAt;
}
