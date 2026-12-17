package com.matias.user_service.service;

import com.matias.user_service.dto.UserRequestDTO;
import com.matias.user_service.dto.UserResponseDTO;
import com.matias.user_service.entity.User;
import com.matias.user_service.mapper.UserMapper;
import com.matias.user_service.repository.UserRepository;
import com.matias.user_service.security.Role;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.matias.user_service.exception.UserNotFoundException;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldSaveUserSuccessfully() {

        // Arrange: preparamos los datos
        UserRequestDTO dto = new UserRequestDTO();
        dto.setName("Matias");
        dto.setEmail("matias@test.com");
        dto.setPassword("Clave123!");

        User user = new User("Matias", "matias@test.com");

        User savedUser = new User("Matias", "matias@test.com");
        savedUser.setId(1L);

        UserResponseDTO expectedResponse =
                new UserResponseDTO(1L, "Matias", "matias@test.com");

        // Simulamos el comportamiento de las dependencias
        when(userMapper.toEntity(dto)).thenReturn(user);
        when(passwordEncoder.encode("Clave123!")).thenReturn("password-encrypted");
        when(repository.save(user)).thenReturn(savedUser);
        when(userMapper.toResponse(savedUser)).thenReturn(expectedResponse);

        // Act: ejecutamos el método que queremos probar
        UserResponseDTO result = userService.save(dto);

        // Assert: verificamos los resultados
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Matias");
        assertThat(result.getEmail()).isEqualTo("matias@test.com");

        assertThat(user.getPassword()).isEqualTo("password-encrypted");
        assertThat(user.getRole()).isEqualTo(Role.USER);

        verify(passwordEncoder).encode("Clave123!");
        verify(repository).save(user);
        verify(userMapper).toResponse(savedUser);
    }

    @Test
    void shouldThrowExceptionWhenPasswordIsBlank() {

        UserRequestDTO dto = new UserRequestDTO();
        dto.setName("Matias");
        dto.setEmail("matias@test.com");
        dto.setPassword(" ");

        org.assertj.core.api.Assertions
                .assertThatThrownBy(() -> userService.save(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("obligatoria");

        verifyNoInteractions(repository, userMapper, passwordEncoder);
    }



    @Test
    void shouldReturnUserWhenIdExists() {

        // Arrange
        Long userId = 1L;

        User user = new User("Matias", "matias@test.com");
        user.setId(userId);

        UserResponseDTO expectedResponse =
                new UserResponseDTO(userId, "Matias", "matias@test.com");

        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(expectedResponse);

        // Act
        UserResponseDTO result = userService.getUserById(userId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(userId);
        assertThat(result.getName()).isEqualTo("Matias");
        assertThat(result.getEmail()).isEqualTo("matias@test.com");

        verify(repository).findById(userId);
        verify(userMapper).toResponse(user);
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {

        // Arrange
        Long userId = 99L;

        when(repository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userService.getUserById(userId))
                .isInstanceOf(UserNotFoundException.class);

        verify(repository).findById(userId);
        verifyNoInteractions(userMapper);
    }



    @Test
    void shouldReturnAllUsers() {

        // Arrange
        User user1 = new User("Matias", "matias@test.com");
        user1.setId(1L);

        User user2 = new User("Juan", "juan@test.com");
        user2.setId(2L);

        UserResponseDTO response1 =
                new UserResponseDTO(1L, "Matias", "matias@test.com");

        UserResponseDTO response2 =
                new UserResponseDTO(2L, "Juan", "juan@test.com");

        when(repository.findAll()).thenReturn(List.of(user1, user2));

        when(userMapper.toResponse(user1)).thenReturn(response1);
        when(userMapper.toResponse(user2)).thenReturn(response2);

        // Act
        List<UserResponseDTO> result = userService.getUsers();

        // Assert
        assertThat(result).hasSize(2);

        assertThat(result.get(0).getName()).isEqualTo("Matias");
        assertThat(result.get(1).getName()).isEqualTo("Juan");

        verify(repository).findAll();
        verify(userMapper).toResponse(user1);
        verify(userMapper).toResponse(user2);
    }



    @Test
    void shouldUpdateUserSuccessfully() {

        // Arrange
        Long userId = 1L;

        User user = new User("Matias", "old@test.com");
        user.setId(userId);

        UserRequestDTO dto = new UserRequestDTO();
        dto.setName("Matias Updated");
        dto.setEmail("new@test.com");

        UserResponseDTO expectedResponse =
                new UserResponseDTO(userId, "Matias Updated", "new@test.com");

        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(repository.save(user)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(expectedResponse);

        // Act
        UserResponseDTO result = userService.updateUser(userId, dto);

        // Assert
        assertThat(result.getName()).isEqualTo("Matias Updated");
        assertThat(result.getEmail()).isEqualTo("new@test.com");

        assertThat(user.getName()).isEqualTo("Matias Updated");
        assertThat(user.getEmail()).isEqualTo("new@test.com");

        verify(repository).findById(userId);
        verify(repository).save(user);
        verify(userMapper).toResponse(user);
    }



    @Test
    void shouldDeleteUserSuccessfully() {

        // Arrange
        Long userId = 1L;

        User user = new User("Matias", "matias@test.com");
        user.setId(userId);

        when(repository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        userService.deleteUser(userId);

        // Assert
        verify(repository).findById(userId);
        verify(repository).delete(user);

        verifyNoInteractions(userMapper, passwordEncoder);
    }


    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingUser() {

        // Arrange
        Long userId = 99L;

        UserRequestDTO dto = new UserRequestDTO();
        dto.setName("Matias");
        dto.setEmail("matias@test.com");

        when(repository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userService.updateUser(userId, dto))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User not found");

        verify(repository).findById(userId);
        verify(repository, never()).save(any(User.class));
        verifyNoInteractions(userMapper, passwordEncoder);
    }


    @Test
    void shouldThrowExceptionWhenDeletingNonExistingUser() {

        // Arrange
        Long userId = 99L;

        when(repository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userService.deleteUser(userId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User not found");

        verify(repository).findById(userId);
        verify(repository, never()).delete(any(User.class));
        verifyNoInteractions(userMapper, passwordEncoder);
    }



}
