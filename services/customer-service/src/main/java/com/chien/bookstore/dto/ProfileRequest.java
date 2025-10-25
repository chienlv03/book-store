package com.chien.bookstore.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@Builder
public class ProfileRequest {
    private String userId;
    private String phoneNumber;
    private String dob;
    private MultipartFile avatar;
}
