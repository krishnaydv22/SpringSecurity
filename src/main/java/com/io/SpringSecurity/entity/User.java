package com.io.SpringSecurity.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Table(name = "users")
@Data
@AllArgsConstructor
@NoArgsConstructor

public class   User {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

   @Column(unique = true, nullable = false)
   private String email;

   @Column(unique = true)
   private String password;

   @ElementCollection(fetch = FetchType.EAGER) //tells JPA “This is a collection of non-entity values”
   @Enumerated(EnumType.STRING)
   @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id")) //join user_id from user role table
   @Column(name ="role") // select role
   private Set<Role> roles;
}
