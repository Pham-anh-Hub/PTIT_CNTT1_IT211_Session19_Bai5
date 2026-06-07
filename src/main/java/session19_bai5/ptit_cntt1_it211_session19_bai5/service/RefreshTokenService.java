package session19_bai5.ptit_cntt1_it211_session19_bai5.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import session19_bai5.ptit_cntt1_it211_session19_bai5.repository.RefreshTokenRepository;
import session19_bai5.ptit_cntt1_it211_session19_bai5.entity.RefreshToken;
import session19_bai5.ptit_cntt1_it211_session19_bai5.entity.User;

@Service
@RequiredArgsConstructor
@Transactional
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    // tạo refresh token
    public RefreshToken createRefreshToken(User user, String deviceId, String token) {

        RefreshToken refreshToken = RefreshToken.builder().user(user).deviceId(deviceId).token(token).revoked(false).build();

        return refreshTokenRepository.save(refreshToken);
    }

    // kiểm tra refresh token
    public RefreshToken verifyRefreshToken(String token) {

        RefreshToken refreshToken = refreshTokenRepository.findByToken(token).orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (refreshToken.isRevoked()) {
            throw new RuntimeException("Refresh token revoked");
        }
        return refreshToken;
    }

    // logout current device
    public void revokeCurrentDevice(Long userId, String deviceId) {

        refreshTokenRepository.revokeByUserIdAndDeviceId(userId, deviceId);
    }

    // logout all devices
    public void revokeAllDevices(Long userId) {

        refreshTokenRepository.revokeAllByUserId(userId);
    }
}