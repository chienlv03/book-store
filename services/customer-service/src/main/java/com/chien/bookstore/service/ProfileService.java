package com.chien.bookstore.service;

import com.chien.bookstore.dto.ProfileRequest;
import com.chien.bookstore.dto.ProfileResponse;
import com.chien.bookstore.model.Profile;
import org.springframework.web.multipart.MultipartFile;

public interface ProfileService {
    ProfileResponse createProfile(ProfileRequest request);

    ProfileResponse updateProfile(ProfileRequest request);

    String uploadAvatar(Integer profileId, MultipartFile file);

    String getAvatarUrl(Integer profileId);
}
