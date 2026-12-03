package crediya.usecase.user;

import crediya.model.user.User;
import crediya.model.user.exceptions.EmailAlreadyRegisteredException;
import crediya.model.user.exceptions.UserNotFoundException;
import crediya.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;

import java.util.logging.Logger;

@RequiredArgsConstructor
public class UserUseCase {
    private static final Logger LOGGER = Logger.getLogger(UserUseCase.class.getName());

    private final UserRepository userRepository;

    public User register(User user) {
        LOGGER.info("Iniciando registro de usuario");
        if (userRepository.existsByCorreoElectronico(user.getCorreoElectronico())) {
            throw new EmailAlreadyRegisteredException();
        }

        User registeredUser = userRepository.save(user);
        LOGGER.info(() -> "Usuario registrado correctamente, id=" + registeredUser.getId());
        return registeredUser;
    }

    public User findById(Long id) {
        User user = userRepository.findById(id);
        if (user == null) {
            throw new UserNotFoundException(id);
        }
        return user;
    }
}
