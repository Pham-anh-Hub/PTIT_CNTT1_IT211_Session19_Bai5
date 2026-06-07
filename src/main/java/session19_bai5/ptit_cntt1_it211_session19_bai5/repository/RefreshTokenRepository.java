package session19_bai5.ptit_cntt1_it211_session19_bai5.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import session19_bai5.ptit_cntt1_it211_session19_bai5.entity.RefreshToken;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    Optional<RefreshToken> findByUserIdAndDeviceId(Long userId, String deviceId);

    @Modifying
    @Query("""
            update RefreshToken r
            set r.revoked = true
            where r.user.id = :userId
            and r.deviceId = :deviceId
            """)
    void revokeByUserIdAndDeviceId(Long userId, String deviceId);

    @Modifying
    @Query("""
            update RefreshToken r
            set r.revoked = true
            where r.user.id = :userId
            """)
    void revokeAllByUserId(Long userId);

    @Modifying
    @Query("""
            delete from RefreshToken r
            where r.revoked = true
            """)
    void deleteAllRevokedTokens();
}