package com.chien.bookstore.mapper;

import com.chien.bookstore.dto.ProfileRequest;
import com.chien.bookstore.dto.ProfileResponse;
import com.chien.bookstore.model.Profile;
import com.chien.bookstore.service.FileStorageService;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class ProfileMapper {

    private ProfileMapper() {}

    public static Profile toEntity(ProfileRequest request, String avatarPath) {
        if (request == null) return null;

        return Profile.builder()
                .userId(request.getUserId())
                .phoneNumber(request.getPhoneNumber())
                .dob(request.getDob())
                .avatarUrl(avatarPath)
                .build();
    }

    public static ProfileResponse toResponse(Profile profile, FileStorageService fileStorageService) {
        if (profile == null) return null;

        String avatarUrl = null;
        if (profile.getAvatarUrl() != null) {
            avatarUrl = fileStorageService.getFileUrl(profile.getAvatarUrl());
        }

        return ProfileResponse.builder()
                .id(profile.getId())
                .userId(profile.getUserId())
                .phoneNumber(profile.getPhoneNumber())
                .dob(profile.getDob())
                .avatarUrl(avatarUrl)
                .createdAt(profile.getCreatedAt() != null ? profile.getCreatedAt().toString() : null)
                .updatedAt(profile.getUpdatedAt() != null ? profile.getUpdatedAt().toString() : null)
                .build();
    }
}
