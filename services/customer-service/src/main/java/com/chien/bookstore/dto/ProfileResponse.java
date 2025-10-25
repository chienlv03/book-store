package com.chien.bookstore.dto;

import lombok.*;

@Getter
@Setter
@Builder
public class ProfileResponse {
    private Integer id;
    private String userId;
    private String phoneNumber;
    private String dob;
    private String avatarUrl;
    private String createdAt;
    private String updatedAt;
}
