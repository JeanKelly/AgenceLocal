package com.example.agencelocal.service;

import com.example.agencelocal.model.User;
import com.example.agencelocal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder; // ✅ Ajoute sa

    public User createUser(User user) {
        // ✅ Enkripte modpas la ANVAN save()
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public boolean userExists(String username, String email) {
        Optional<User> byUsername = userRepository.findByUsername(username);
        Optional<User> byEmail    = userRepository.findByEmail(email);
        return byUsername.isPresent() || byEmail.isPresent();
    }
}