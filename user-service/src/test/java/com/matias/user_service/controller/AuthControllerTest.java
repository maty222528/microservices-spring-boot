
package com.matias.user_service.controller;

import com.matias.user_service.dto.AuthResponseDTO;
import com.matias.user_service.entity.User;
import com.matias.user_service.security.CustomUserDetails;
import com.matias.user_service.security.JwtService;
import com.matias.user_service.security.Role;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.security.authentication.BadCredentialsException;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(authController)
                .build();
    }

    @Test
    void shouldLoginSuccessfully() throws Exception {

        User user = new User("Matias", "matias@test.com");
        user.setId(1L);
        user.setPassword("password-encrypted");
        user.setRole(Role.USER);

        CustomUserDetails userDetails = new CustomUserDetails(user);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        when(authentication.getPrincipal()).thenReturn(userDetails);

        when(jwtService.generateToken(userDetails))
                .thenReturn("fake-jwt-token");

        mockMvc.perform(post("/auth/login")
                .contentType("application/json")
                .content("""
                        {
                            "email": "matias@test.com",
                            "password": "Clave123!"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("fake-jwt-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"));

        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class));

        verify(jwtService).generateToken(userDetails);
    }


    @Test
    void shouldReturnUnauthorizedWhenCredentialsAreInvalid() throws Exception {

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/auth/login")
                .contentType("application/json")
                .content("""
                        {
                            "email": "matias@test.com",
                            "password": "WrongPassword123"
                        }
                        """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/auth/login"));

        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class));

        verifyNoInteractions(jwtService);
    }


    @Test
    void shouldRejectLoginWhenEmailIsInvalid() throws Exception {

        mockMvc.perform(post("/auth/login")
                .contentType("application/json")
                .content("""
                        {
                            "email": "email-invalido",
                            "password": "Clave123!"
                        }
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authenticationManager, jwtService);
    }

    @Test
    void shouldRejectLoginWhenPasswordIsTooShort() throws Exception {

        mockMvc.perform(post("/auth/login")
                .contentType("application/json")
                .content("""
                        {
                            "email": "matias@test.com",
                            "password": "123"
                        }
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authenticationManager, jwtService);
    }


    @Test
    void shouldRejectLoginWhenEmailAndPasswordAreBlank() throws Exception {

        mockMvc.perform(post("/auth/login")
                .contentType("application/json")
                .content("""
                        {
                            "email": "",
                            "password": ""
                        }
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authenticationManager, jwtService);
    }


}
