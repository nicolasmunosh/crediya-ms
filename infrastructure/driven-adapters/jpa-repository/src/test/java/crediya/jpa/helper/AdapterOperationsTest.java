package crediya.jpa.helper;

import crediya.jpa.JPARepository;
import crediya.jpa.JPARepositoryAdapter;
import crediya.jpa.entity.UserEntity;
import crediya.model.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivecommons.utils.ObjectMapper;
import org.reactivecommons.utils.ObjectMapperImp;
import org.springframework.data.domain.Example;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class AdapterOperationsTest {

    @Mock
    private JPARepository repository;

    @Mock
    private ObjectMapper objectMapper;

    private JPARepositoryAdapter adapter;

    private User user;
    private UserEntity userEntity;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        user = User.builder().build();
        userEntity = new UserEntity();

        when(objectMapper.map(user, UserEntity.class)).thenReturn(userEntity);
        when(objectMapper.map(userEntity, User.class)).thenReturn(user);

        adapter = new JPARepositoryAdapter(repository, objectMapper);
    }

    @Test
    void testSave() {
        when(repository.saveAndFlush(userEntity)).thenReturn(userEntity);

        User result = adapter.save(user);

        assertEquals(user, result);
    }

    @Test
    void testSaveMapsDuplicateEmailConstraint() {
        SQLException sqlException = new SQLException("Duplicate email", "23505");
        when(repository.saveAndFlush(userEntity))
                .thenThrow(new DataIntegrityViolationException("Duplicate email", sqlException));

        assertThrows(
                crediya.model.user.exceptions.EmailAlreadyRegisteredException.class,
                () -> adapter.save(user)
        );
    }

    @Test
    void testSaveMapsEntityToDomainWithRealMapper() {
        ObjectMapper realMapper = new ObjectMapperImp();
        User source = User.builder().nombres("Ana").apellidos("Perez").build();
        UserEntity savedEntity = new UserEntity();
        savedEntity.setId(1L);
        savedEntity.setNombres("Ana");
        savedEntity.setApellidos("Perez");
        when(repository.saveAndFlush(any(UserEntity.class))).thenReturn(savedEntity);

        JPARepositoryAdapter realAdapter = new JPARepositoryAdapter(repository, realMapper);

        User result = realAdapter.save(source);

        assertEquals(1L, result.getId());
        assertEquals("Ana", result.getNombres());
        assertEquals("Perez", result.getApellidos());
    }

    @Test
    void testSaveAllEntities() {
        List<User> users = List.of(user, user);
        List<UserEntity> entityList = List.of(userEntity, userEntity);

        when(repository.saveAll(entityList)).thenReturn(entityList);

        List<User> result = adapter.saveAllEntities(users);

        assertEquals(users, result);
    }

    @Test
    void testFindById() {
        Long id = 1L;

        when(repository.findById(id)).thenReturn(Optional.of(userEntity));

        User result = adapter.findById(id);

        assertEquals(user, result);
    }

    @Test
    void testFindAll() {
        List<UserEntity> entityList = List.of(userEntity, userEntity);
        List<User> users = List.of(user, user);

        when(repository.findAll()).thenReturn(entityList);

        List<User> result = adapter.findAll();

        assertEquals(users, result);
    }

    @Test
    void testFindByExample() {
        List<UserEntity> entityList = List.of(userEntity, userEntity);
        List<User> users = List.of(user, user);

        when(repository.findAll(any(Example.class))).thenReturn(entityList);

        List<User> result = adapter.findByExample(user);

        assertEquals(users, result);
    }
}