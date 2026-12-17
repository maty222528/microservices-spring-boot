package com.matias.user_service.service;

import com.matias.user_service.dto.UserRequestDTO;
import com.matias.user_service.dto.UserResponseDTO;
import com.matias.user_service.entity.User;
import com.matias.user_service.exception.UserNotFoundException;
import com.matias.user_service.mapper.UserMapper;
import com.matias.user_service.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import com.matias.user_service.security.Role;


@Service
public class UserService {


	 private final UserRepository repository;
	 private final UserMapper userMapper;
	 private final PasswordEncoder passwordEncoder;

	    public UserService(UserRepository repository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
	        this.repository = repository;
	        this.userMapper = userMapper;
			this.passwordEncoder = passwordEncoder;
	    }

	    public List<UserResponseDTO> getUsers() {
	        return repository.findAll()
	        		.stream()
	                .map(userMapper::toResponse)
	                .toList();
	    }
	    
	    public UserResponseDTO getUserById(Long id){

	        User user = repository.findById(id)
	                .orElseThrow(() -> new UserNotFoundException(id));

	        return userMapper.toResponse(user);

	    }
	    
	    public UserResponseDTO updateUser(Long id, UserRequestDTO dto){

	        User user = repository.findById(id)
	                .orElseThrow(() -> new RuntimeException("User not found"));

	        user.setName(dto.getName());
	        user.setEmail(dto.getEmail());

	        User updated = repository.save(user);

	        return userMapper.toResponse(updated);	    
	    }
	    
	    public void deleteUser(Long id){

	        User user = repository.findById(id)
	           .orElseThrow(() -> new RuntimeException("User not found"));

	        repository.delete(user);

	    }
	    
	    
	    public UserResponseDTO save(UserRequestDTO dto){

			if (dto.getPassword() == null || dto.getPassword().isBlank()) {
        		throw new IllegalArgumentException("La contraseña es obligatoria");
    		}

	        User user = userMapper.toEntity(dto);

			user.setPassword(passwordEncoder.encode(dto.getPassword()));

			user.setRole(Role.USER);

	        User saved = repository.save(user);

	        return userMapper.toResponse(saved);
	    }

}
