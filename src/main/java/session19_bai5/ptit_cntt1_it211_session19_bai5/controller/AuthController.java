package session19_bai5.ptit_cntt1_it211_session19_bai5.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import session19_bai5.ptit_cntt1_it211_session19_bai5.entity.request.LoginRequest;
import session19_bai5.ptit_cntt1_it211_session19_bai5.entity.request.LogoutRequest;
import session19_bai5.ptit_cntt1_it211_session19_bai5.entity.request.RefreshRequest;
import session19_bai5.ptit_cntt1_it211_session19_bai5.service.RefreshTokenService;
import session19_bai5.ptit_cntt1_it211_session19_bai5.jwt.TokenProvider;
import session19_bai5.ptit_cntt1_it211_session19_bai5.repository.UserRepository;
import session19_bai5.ptit_cntt1_it211_session19_bai5.entity.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;

    private final TokenProvider tokenProvider;

    private final RefreshTokenService refreshTokenService;

    private final UserRepository userRepository;

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        // xác thực username/password
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        // lấy user
        User user = userRepository.findByUsername(request.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        // tạo access token
        String accessToken = tokenProvider.generateAccessToken(user);
        // tạo refresh token
        String refreshTokenValue = tokenProvider.generateRefreshToken(user);
        // lưu refresh token xuống database
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user, request.getDeviceId(), refreshTokenValue);

        return ResponseEntity.ok(Map.of("accessToken", accessToken, "refreshToken", refreshToken.getToken()));
    }


    // REFRESH TOKEN
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshRequest request) {

        // kiểm tra refresh token hợp lệ
        RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(request.getRefreshToken());

        // validate jwt refresh token
        if (!tokenProvider.validateToken(refreshToken.getToken())) {
            throw new RuntimeException("Refresh token expired");
        }

        User user = refreshToken.getUser();

        // cấp access token mới
        String newAccessToken = tokenProvider.generateAccessToken(user);

        return ResponseEntity.ok(Map.of("accessToken", newAccessToken));
    }


    // LOGOUT CURRENT DEVICE
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody LogoutRequest request) {

        refreshTokenService.revokeCurrentDevice(request.getUserId(), request.getDeviceId());

        return ResponseEntity.ok(Map.of("message", "Logout current device success"));
    }


    // LOGOUT ALL DEVICES
    @PostMapping("/logoutAllDevices")
    public ResponseEntity<?> logoutAllDevices(@RequestParam Long userId) {

        refreshTokenService.revokeAllDevices(userId);

        return ResponseEntity.ok(Map.of("message", "All devices logged out"));
    }
}