package com.lab.userauth.service;
import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.lab.userauth.model.User;
import com.lab.userauth.repository.UserRepository;
 
@Service
public class UserService implements UserDetailsService {
 
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
 
    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
 
    // Хэрэглэгч бүртгэх
    public User registerUser(String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Хэрэглэгч аль хэдийн бүртгэлтэй байна!");
        }
        String hashedPassword = passwordEncoder.encode(password);
        User user = new User(username, hashedPassword, "ROLE_USER");
        return userRepository.save(user);
    }
 
    // Хэрэглэгч хайх
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
 
    // Spring Security-д шаардлагатай
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Хэрэглэгч олдсонгүй: " + username));
 
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole().replace("ROLE_", ""))
                .build();
    }
}