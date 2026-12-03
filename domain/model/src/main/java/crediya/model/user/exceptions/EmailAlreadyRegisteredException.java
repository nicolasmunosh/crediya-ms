package crediya.model.user.exceptions;

public class EmailAlreadyRegisteredException extends RuntimeException {
    public EmailAlreadyRegisteredException() {
        super("El correo electrónico ya se encuentra registrado.");
    }
}
