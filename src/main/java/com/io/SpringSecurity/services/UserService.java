package com.io.SpringSecurity.services;

import com.io.SpringSecurity.entity.User;
import com.io.SpringSecurity.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("user not found"));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(mapToRolesToAuthorities(user))
                .build();

    }



    private Collection<? extends GrantedAuthority> mapToRolesToAuthorities(User user){
        return user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority( "ROLE_" + role.name()))
                .collect(Collectors.toList());
    }
}
