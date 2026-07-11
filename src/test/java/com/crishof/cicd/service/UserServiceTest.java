package com.crishof.cicd.service;

import com.crishof.cicd.dto.UserRequest;
import com.crishof.cicd.dto.UserResponse;
import com.crishof.cicd.entity.User;
import com.crishof.cicd.repository.UserRepository;
import com.crishof.cicd.service.impl.UserServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService — Tests unitarios")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Nested
    @DisplayName("create()")
    class CreateTests {

        @Test
        @DisplayName("Debe crear usuario cuando email y username son únicos")
        void should_create_user_when_data_is_unique() {
            UserRequest request = new UserRequest("alice", "alice@test.com");
            User saved = new User("alice", "alice@test.com");
            ReflectionTestUtils.setField(saved, "id", 1L);

            when(userRepository.existsByEmail("alice@test.com")).thenReturn(false);
            when(userRepository.existsByUsername("alice")).thenReturn(false);
            when(userRepository.save(any(User.class))).thenReturn(saved);

            UserResponse result = userService.create(request);

            assertThat(result.username()).isEqualTo("alice");
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Debe lanzar excepción si el email ya existe")
        void should_throw_when_email_exists() {
            when(userRepository.existsByEmail(any())).thenReturn(true);

            UserRequest request = new UserRequest("bob", "existing@test.com");

            assertThatThrownBy(() -> userService.create(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Email");

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debe lanzar excepción si el username ya existe")
        void should_throw_when_username_exists() {
            when(userRepository.existsByEmail(any())).thenReturn(false);
            when(userRepository.existsByUsername("bob")).thenReturn(true);

            UserRequest request = new UserRequest("bob", "new@test.com");

            assertThatThrownBy(() -> userService.create(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Username");

            verify(userRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindByIdTests {

        @Test
        @DisplayName("Debe retornar el usuario cuando existe")
        void should_return_user_when_found() {
            User user = new User("alice", "alice@test.com");
            ReflectionTestUtils.setField(user, "id", 7L);
            when(userRepository.findById(7L)).thenReturn(java.util.Optional.of(user));

            UserResponse result = userService.findById(7L);

            assertThat(result.id()).isEqualTo(7L);
            assertThat(result.email()).isEqualTo("alice@test.com");
        }

        @Test
        @DisplayName("Debe lanzar excepción cuando no existe")
        void should_throw_when_not_found() {
            when(userRepository.findById(99L)).thenReturn(java.util.Optional.empty());

            assertThatThrownBy(() -> userService.findById(99L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("no encontrado");
        }
    }

    @Nested
    @DisplayName("findAll()")
    class FindAllTests {

        @Test
        @DisplayName("Debe retornar lista de todos los usuarios")
        void should_return_all_users() {
            User u1 = new User("alice", "alice@test.com");
            User u2 = new User("bob", "bob@test.com");
            when(userRepository.findAll()).thenReturn(List.of(u1, u2));

            List<UserResponse> result = userService.findAll();

            assertThat(result).hasSize(2);
        }
    }
}
