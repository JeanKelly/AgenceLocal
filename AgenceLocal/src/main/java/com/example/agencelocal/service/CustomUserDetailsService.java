/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.agencelocal.service;

/**
 *
 * @author KHAdmin
 */

import com.example.agencelocal.model.User;
import com.example.agencelocal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        System.out.println("🔐 CustomUserDetailsService ap chèche: " + usernameOrEmail);
        
        // 1. Eseye chèche pa username
        User user = userRepository.findByUsername(usernameOrEmail).orElse(null);
        
        // 2. Si pa jwenn, chèche pa email
        if (user == null) {
            user = userRepository.findByEmail(usernameOrEmail)
                    .orElseThrow(() -> {
                        System.out.println("❌ Pa jwenn ni pa username ni pa email: " + usernameOrEmail);
                        return new UsernameNotFoundException("Utilisateur non trouvé avec: " + usernameOrEmail);
                    });
            System.out.println("✅ Jwenn itilizatè pa EMAIL: " + user.getEmail());
        } else {
            System.out.println("✅ Jwenn itilizatè pa USERNAME: " + user.getUsername());
        }

        // Konvèti role enum an String pou Spring Security
        String roleAuthority = user.getRole().name(); // eg. "ROLE_ADMIN", "ROLE_USER", "ROLE_AGENT"
        
        System.out.println("   → Retounen username: " + user.getUsername() + ", Role: " + roleAuthority);
        
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),  // authentication.getName() ap retounen sa
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority(roleAuthority))
        );
    }
}