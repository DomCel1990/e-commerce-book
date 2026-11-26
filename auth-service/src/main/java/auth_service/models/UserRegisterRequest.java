package auth_service.models;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegisterRequest {

    private String name;
    private String surname;
    private String dateBorn;
    private String userName;
    private String password;

}
