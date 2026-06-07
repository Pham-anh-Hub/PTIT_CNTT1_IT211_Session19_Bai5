package session19_bai5.ptit_cntt1_it211_session19_bai5.entity.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {

    private String username;

    private String password;

    private String deviceId;
}