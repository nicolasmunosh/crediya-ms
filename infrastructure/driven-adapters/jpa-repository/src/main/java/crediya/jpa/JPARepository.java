package crediya.jpa;

import crediya.jpa.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JPARepository extends JpaRepository<UserEntity, Long> {
    boolean existsByCorreoElectronico(String correoElectronico);
}