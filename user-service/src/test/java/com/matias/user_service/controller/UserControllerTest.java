
package com.matias.user_service.controller;

import com.matias.user_service.dto.UserResponseDTO;
import com.matias.user_service.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.matias.user_service.dto.UserRequestDTO;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import com.matias.user_service.dto.UserRequestDTO;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(userController)
                .build();
    }

    @Test
    void shouldReturnAllUsers() throws Exception {

        UserResponseDTO user = new UserResponseDTO(
                1L,
                "Matias",
                "matias@test.com"
        );

        when(userService.getUsers()).thenReturn(List.of(user));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Matias"))
                .andExpect(jsonPath("$[0].email").value("matias@test.com"));

        verify(userService).getUsers();
    }


    @Test
    void shouldReturnUserById() throws Exception {

        UserResponseDTO user = new UserResponseDTO(
                1L,
                "Matias",
                "matias@test.com"
        );

        when(userService.getUserById(1L)).thenReturn(user);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Matias"))
                .andExpect(jsonPath("$.email").value("matias@test.com"));

        verify(userService).getUserById(1L);
    }


    @Test
    void shouldCreateUser() throws Exception {

        UserResponseDTO user = new UserResponseDTO(
                1L,
                "Matias",
                "matias@test.com"
        );

        when(userService.save(any(UserRequestDTO.class)))
                .thenReturn(user);

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Matias",
                            "email": "matias@test.com",
                            "password": "Clave123!"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Matias"))
                .andExpect(jsonPath("$.email").value("matias@test.com"));

        verify(userService).save(any(UserRequestDTO.class));
    }



    @Test
    void shouldUpdateUser() throws Exception {

        UserResponseDTO user = new UserResponseDTO(
                1L,
                "Matias Actualizado",
                "matias.updated@test.com"
        );

        when(userService.updateUser(
                eq(1L),
                any(UserRequestDTO.class)
        )).thenReturn(user);

        mockMvc.perform(put("/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Matias Actualizado",
                            "email": "matias.updated@test.com",
                            "password": "Clave123!"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Matias Actualizado"))
                .andExpect(jsonPath("$.email").value("matias.updated@test.com"));

        verify(userService).updateUser(
                eq(1L),
                any(UserRequestDTO.class)
        );
    }


    @Test
    void shouldDeleteUser() throws Exception {

        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(userService).deleteUser(1L);
    }


}
