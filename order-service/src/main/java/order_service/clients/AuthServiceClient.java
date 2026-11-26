package order_service.clients;

import order_service.model.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

@FeignClient(name = "app", url = "http://app:8083", dismiss404 = true)
public interface AuthServiceClient {

    @GetMapping("/users/{id}")
    Optional<UserDTO> getUserById(@PathVariable Long id);

}
