package com.matias.user_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.matias.user_service.dto.UserRequestDTO;
import com.matias.user_service.dto.UserResponseDTO;
import com.matias.user_service.service.UserService;

import jakarta.validation.Valid;

import java.util.List;


@RestController
@RequestMapping("/users")
public class UserController {

	  private final UserService userService;

	    public UserController(UserService userService){
	        this.userService = userService;
	    }
	    

	    @GetMapping
	    public List<UserResponseDTO> getUsers(){
	        return userService.getUsers();
	    }
	    
	    
	    //ResponseEntity.ok -> Como es el msj de rta, ejm 'OK 200'
	    @GetMapping("/{id}")
	    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id){
	        return ResponseEntity.ok(userService.getUserById(id)); 
	    }
	    
	    
	    @PutMapping("/{id}")
	    public UserResponseDTO updateUser(@PathVariable Long id, @Valid @RequestBody UserRequestDTO dto){
	        return userService.updateUser(id, dto);
	    }
	    
	    
	    @DeleteMapping("/{id}")
	    public ResponseEntity<Void> deleteUser(@PathVariable Long id){
	    	userService.deleteUser(id);
	    	
	    	return ResponseEntity.noContent().build();
	    }    
	    
	    //@Valid -> Activar validación en Controller
	    @PostMapping
	    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO dto){
	    	UserResponseDTO response =
	    			userService.save(dto);


	        return ResponseEntity
	                .status(HttpStatus.CREATED)
	                .body(response);
	    }
}