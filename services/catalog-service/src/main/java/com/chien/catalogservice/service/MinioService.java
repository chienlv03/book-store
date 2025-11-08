package com.chien.catalogservice.service;

import io.minio.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MinioService {

    private final MinioClient minioClient;

    @Value("${minio.bucket}")
    private String bucketName;

    @Value("${minio.url}")
    private String minioUrl;

    @PostConstruct
    public void init() {
        try {
            boolean bucketExists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!bucketExists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize MinIO bucket: " + bucketName, e);
        }
    }

    /**
     * Upload file vào MinIO
     */
    public List<String> uploadFiles(String isbn, MultipartFile[] files) {
        List<String> imageUrls = new ArrayList<>();
        if (files == null) {
            return imageUrls;
        }

        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                try {
                    String objectName = isbn + "-" + System.nanoTime() + "-" + file.getOriginalFilename();
                    InputStream inputStream = file.getInputStream();
                    minioClient.putObject(
                            PutObjectArgs.builder()
                                    .bucket(bucketName)
                                    .object(objectName)
                                    .stream(inputStream, file.getSize(), -1)
                                    .contentType(file.getContentType())
                                    .build()
                    );
                    imageUrls.add(minioUrl + "/" + bucketName + "/" + objectName);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to upload file to MinIO: " + file.getOriginalFilename(), e);
                }
            }
        }
        return imageUrls;
    }

    /**
     * Xóa file khỏi MinIO
     */
    public void deleteFile(String imageUrl) {
        try {
            // Extract object name from URL (e.g., http://localhost:9000/book-covers/isbn-uuid-filename.jpg -> isbn-uuid-filename.jpg)
            String objectName = imageUrl.replace(minioUrl + "/" + bucketName + "/", "");
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete file from MinIO: " + imageUrl, e);
        }
    }
}
