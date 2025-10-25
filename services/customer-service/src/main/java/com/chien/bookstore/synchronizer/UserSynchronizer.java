package com.chien.bookstore.synchronizer;

import com.chien.bookstore.mapper.UserMapper;
import com.chien.bookstore.model.User;
import com.chien.bookstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserSynchronizer {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    /**
     * Đồng bộ thông tin người dùng từ token JWT (Keycloak)
     * vào database (chỉ thực hiện khi user đăng nhập).
     */
    public void synchronizeWithIdp(Jwt token) {
        log.info("🔁 Bắt đầu đồng bộ người dùng từ Keycloak");

        getUserEmail(token).ifPresentOrElse(userEmail -> {
            log.debug("Tìm người dùng có email: {}", userEmail);
            Optional<User> existingUserOpt = userRepository.findByEmail(userEmail);

            User userFromToken = userMapper.fromTokenAttributes(token.getClaims());

            if (existingUserOpt.isPresent()) {
                User existingUser = existingUserOpt.get();

                // Giữ nguyên ID cũ
                userFromToken.setId(existingUser.getId());

                // Kiểm tra xem có thay đổi không trước khi lưu
                if (!existingUser.equals(userFromToken)) {
                    log.info("Cập nhật thông tin người dùng {} trong DB", userEmail);
                    userRepository.save(userFromToken);
                } else {
                    log.debug("Người dùng {} không có thay đổi, bỏ qua lưu DB", userEmail);
                }

            } else {
                log.info("Thêm mới người dùng {} từ Keycloak", userEmail);
                userRepository.save(userFromToken);
            }

        }, () -> log.warn("⚠️ Không tìm thấy email trong token, bỏ qua đồng bộ."));
    }

    private Optional<String> getUserEmail(Jwt token) {
        Map<String, Object> claims = token.getClaims();
        return Optional.ofNullable(claims.get("email"))
                .map(Object::toString)
                .filter(email -> !email.isBlank());
    }
}
