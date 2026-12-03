package crediya.model.user.gateways;

import crediya.model.user.User;

public interface UserRepository {
    boolean existsByCorreoElectronico(String correoElectronico);

    User findById(Long id);

    User save(User user);
}
