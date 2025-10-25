package com.chien.bookstore.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class AddressRequest {
    private String userId;
    private String province;
    private String district;
    private String commune;
}
