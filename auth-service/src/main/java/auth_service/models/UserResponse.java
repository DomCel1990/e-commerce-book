package auth_service.models;

import lombok.Data;

@Data
public class UserResponse {

    private String name;
    private String surname;
    private String dateBorn;
    private String userName;

    private Long id;

    public UserResponse(String name, String surname, String dateBorn, String userName, Long id) {
        this.name = name;
        this.surname = surname;
        this.dateBorn = dateBorn;
        this.userName = userName;
        this.id = id;
    }

    public UserResponse(String name, String surname, String dateBorn, String userName) {
        this.name = name;
        this.surname = surname;
        this.dateBorn = dateBorn;
        this.userName = userName;
    }
}
