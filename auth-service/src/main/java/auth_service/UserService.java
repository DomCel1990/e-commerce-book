package auth_service;

import auth_service.entities.User;
import auth_service.entities.UserCredential;
import auth_service.models.UserRegisterRequest;
import auth_service.models.UserResponse;
import auth_service.repositories.UserCredentialRepository;
import auth_service.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserService {

    private final UserCredentialRepository userCredentialRepository;
    private final UserRepository userRepository;

    public UserService(UserCredentialRepository userCredentialRepository, UserRepository userRepository) {
        this.userCredentialRepository = userCredentialRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponse registerUser(UserRegisterRequest userRegisterRequest) {
        UserCredential userCredential = new UserCredential();
        userCredential.setUserName(userRegisterRequest.getUserName());
        userCredential.setPassword(userRegisterRequest.getPassword());

        User user = new User();
        user.setName(userRegisterRequest.getName());
        user.setDateBorn(userRegisterRequest.getDateBorn());
        user.setSurname(userRegisterRequest.getSurname());

        userCredential.setUser(user);

        userCredentialRepository.save(userCredential);

        return new UserResponse(user.getName(), user.getSurname(), user.getDateBorn(), userCredential.getUserName());
    }

    @Transactional(readOnly = true)
    public UserResponse getUser (Long id) {
        User user = userRepository.findById(id).orElseThrow(
                () -> new RuntimeException(String.format("Utente con id: %d non trovato", id)));

        return new UserResponse(user.getName(), user.getSurname(), user.getDateBorn(), user.getUserCredential().getUserName(), user.getId());
    }

}
