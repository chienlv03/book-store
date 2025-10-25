package com.chien.bookstore.service;

import com.chien.bookstore.dto.ProfileRequest;
import com.chien.bookstore.dto.ProfileResponse;
import com.chien.bookstore.mapper.ProfileMapper;
import com.chien.bookstore.model.Profile;
import com.chien.bookstore.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository profileRepository;
    private final FileStorageService fileStorageService;

    @Override
    public ProfileResponse createProfile(ProfileRequest request) {
        if (request.getUserId() == null || request.getUserId().isEmpty()) {
            throw new IllegalArgumentException("User ID là bắt buộc để tạo profile!");
        }

        if (profileRepository.existsByUserId(request.getUserId())) {
            throw new RuntimeException("Profile đã tồn tại cho userId: " + request.getUserId());
        }

        String avatarPath = null;
        MultipartFile avatar = request.getAvatar();
        if (avatar != null && !avatar.isEmpty()) {
            avatarPath = fileStorageService.uploadFile(avatar);
        }

        Profile profile = ProfileMapper.toEntity(request, avatarPath);
        Profile saved = profileRepository.save(profile);
        return ProfileMapper.toResponse(saved, fileStorageService);
    }

    @Override
    public ProfileResponse updateProfile(ProfileRequest request) {
        Profile profile = profileRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy profile của user: " + request.getUserId()));

        // Cập nhật các trường nếu có giá trị mới
        if (request.getPhoneNumber() != null) profile.setPhoneNumber(request.getPhoneNumber());
        if (request.getDob() != null) profile.setDob(request.getDob());

        // Nếu có avatar mới thì upload và thay thế
        MultipartFile avatar = request.getAvatar();
        if (avatar != null && !avatar.isEmpty()) {
            String newPath = fileStorageService.uploadFile(avatar);
            profile.setAvatarUrl(newPath);
        }

        Profile updated = profileRepository.save(profile);
        return ProfileMapper.toResponse(updated, fileStorageService);
    }


    @Override
    public String uploadAvatar(Integer profileId, MultipartFile file) {
        // Kiểm tra profile tồn tại
        Profile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy profile ID: " + profileId));

        // Upload file lên MinIO → nhận lại tên file
        String fileName = fileStorageService.uploadFile(file);

        // Cập nhật avatarPath trong DB
        profile.setAvatarUrl(fileName);
        profileRepository.save(profile);

        // Trả về URL có thể truy cập ảnh
        return fileStorageService.getFileUrl(fileName);
    }

    @Override
    public String getAvatarUrl(Integer profileId) {
        Profile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy profile ID: " + profileId));

        if (profile.getAvatarUrl() == null) {
            throw new RuntimeException("Profile chưa có ảnh đại diện");
        }

        return fileStorageService.getFileUrl(profile.getAvatarUrl());
    }
}
