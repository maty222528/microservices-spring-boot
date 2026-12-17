package com.matias.user_service.entity;

import java.util.List;

import jakarta.persistence.*;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import com.matias.user_service.security.Role;

@Entity
@Table(name = "USERS")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;
    
    //Entonces Adress es el dueño de la relación. La relación ya está definida en el atributo user de Adress
    @OneToMany(mappedBy="user")
    private List<Adress> orders;

   

    
    public User() {
    }

    public User(String name, String email) {
        this.name = name;
        this.email = email;
    }
    

    // getters y setters
    public Long getId() {
        return id;
    }
    
	public void setId(Long id) {
		this.id = id;
	}

    public String getName() {
        return name;
    }
    
	public void setName(String name) {
		this.name = name;
	}

    public String getEmail() {
        return email;
    }
    
	public void setEmail(String email) {
		this.email = email;
	}

    public String getPassword() {
    return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
    return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
