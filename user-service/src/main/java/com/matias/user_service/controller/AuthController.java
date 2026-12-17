
package com.matias.user_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.matias.user_service.dto.AuthResponseDTO;
import com.matias.user_service.dto.LoginRequestDTO;
import com.matias.user_service.security.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import com.matias.user_service.dto.ErrorApiResponse;

import jakarta.validation.Valid;

import java.time.LocalDateTime;
import jakarta.servlet.http.HttpServletRequest;
import com.matias.user_service.security.CustomUserDetails;


@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    //@Valid Le indica a Spring que ejecute las validaciones declaradas en LoginRequestDTO antes de ejecutar el método del controller
    @PostMapping("/login")
    public ResponseEntity<?> login(
        @Valid @RequestBody LoginRequestDTO request,
        HttpServletRequest httpRequest)
    {

       try  {
           Authentication authentication =
                authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                    )
                );

            CustomUserDetails userDetails =
            (CustomUserDetails) authentication.getPrincipal();

            String token = jwtService.generateToken(userDetails);

            AuthResponseDTO response =
                    new AuthResponseDTO(token, "Bearer");

            return ResponseEntity.ok(response);
        }
        catch (AuthenticationException ex) {

            ErrorApiResponse error = new ErrorApiResponse(
                    LocalDateTime.now(),
                    401,
                    "Email o contraseña incorrectos",
                    httpRequest.getRequestURI()
            );

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(error);
        }
    }
}
