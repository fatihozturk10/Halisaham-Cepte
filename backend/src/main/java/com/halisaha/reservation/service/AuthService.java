package com.halisaha.reservation.service;

import com.halisaha.reservation.dto.AuthDto;
import com.halisaha.reservation.entity.User;
import com.halisaha.reservation.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User register(AuthDto.RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Kullanıcı adı zaten mevcut");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email zaten mevcut");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Rol atama (Varsayılan: USER)
        if (request.getRole() != null && !request.getRole().isEmpty()) {
            user.setRole(request.getRole());
        } else {
            user.setRole("USER");
        }

        return userRepository.save(user);
    }

    public User login(AuthDto.LoginRequest request) {
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                return user;
            }
        }
        throw new RuntimeException("Geçersiz kullanıcı adı veya şifre");
    }

    public void forgotPassword(AuthDto.ForgotPasswordRequest request) {
        // 1. Check if user exists
        if (!userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Bu email adresi ile kayıtlı kullanıcı bulunamadı.");
        }

        // 2. Simulate sending code (In real world, send email here)
        System.out.println("==========================================");
        System.out.println("FORGOT PASSWORD CODE FOR " + request.getEmail() + ": 1234");
        System.out.println("==========================================");
    }

    public void resetPassword(AuthDto.ResetPasswordRequest request) {
        // 1. Verify Code (Mock: always "1234")
        if (!"1234".equals(request.getCode())) {
            throw new RuntimeException("Geçersiz doğrulama kodu.");
        }

        // 2. Find User
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı."));

        // 3. Update Password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}
