package session19_bai5.ptit_cntt1_it211_session19_bai5.entity.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AuthResponse {

    private String accessToken;

    private String refreshToken;
}