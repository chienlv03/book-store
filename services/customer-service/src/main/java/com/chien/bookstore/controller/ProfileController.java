package com.chien.bookstore.controller;

import com.chien.bookstore.dto.ProfileRequest;
import com.chien.bookstore.dto.ProfileResponse;
import com.chien.bookstore.mapper.ProfileMapper;
import com.chien.bookstore.model.Profile;
import com.chien.bookstore.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/profiles")
public class ProfileController {

    private final ProfileService profileService;

    @PostMapping("/create")
    public ResponseEntity<ProfileResponse> createProfile(
            @RequestParam("userId") String userId,
            @RequestParam("phoneNumber") String phoneNumber,
            @RequestParam("dateOfBirth") String dateOfBirth,
            @RequestParam(value = "avatar", required = false) MultipartFile avatar) {

        ProfileRequest request = ProfileRequest.builder()
                .userId(userId)
                .phoneNumber(phoneNumber)
                .dob(dateOfBirth)
                .avatar(avatar)
                .build();

        return ResponseEntity.ok(profileService.createProfile(request));
    }

    @PutMapping("/update")
    public ResponseEntity<ProfileResponse> updateProfile(
            @RequestParam("userId") String userId,
            @RequestParam(value = "phoneNumber", required = false) String phoneNumber,
            @RequestParam(value = "dob", required = false) String dob,
            @RequestParam(value = "avatar", required = false) MultipartFile avatar
    ) {
        ProfileRequest request = ProfileRequest.builder()
                .userId(userId)
                .phoneNumber(phoneNumber)
                .dob(dob)
                .avatar(avatar)
                .build();

        return ResponseEntity.ok(profileService.updateProfile(request));
    }

    @PostMapping("/{id}/avatar")
    public ResponseEntity<String> uploadAvatar(
            @PathVariable("id") Integer profileId,
            @RequestParam("file") MultipartFile file) {

        String avatarUrl = profileService.uploadAvatar(profileId, file);
        return ResponseEntity.ok(avatarUrl);
    }

    @GetMapping("/{id}/avatar")
    public ResponseEntity<String> getAvatarUrl(@PathVariable("id") Integer profileId) {
        String url = profileService.getAvatarUrl(profileId);
        return ResponseEntity.ok(url);
    }
}
