package com.halisaha.reservation.service;

import com.halisaha.reservation.dto.UserUpdateRequest;
import com.halisaha.reservation.entity.User;
import com.halisaha.reservation.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));
    }

    public User updateUser(Long id, UserUpdateRequest request) {
        System.out.println("Update Request for User ID: " + id);
        System.out.println("Payload - Phone: " + request.getPhoneNumber() + ", Email: " + request.getEmail());

        User user = getUserById(id);

        if (request.getUsername() != null && !request.getUsername().isEmpty()) {
            // Check uniqueness if changing
            if (!user.getUsername().equals(request.getUsername())
                    && userRepository.existsByUsername(request.getUsername())) {
                throw new RuntimeException("Bu kullanıcı adı zaten alınmış");
            }
            user.setUsername(request.getUsername());
        }

        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            if (!user.getEmail().equals(request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("Bu email zaten kullanımda");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        if (request.getPhoneNumber() != null && !request.getPhoneNumber().isEmpty()) {
            user.setPhoneNumber(request.getPhoneNumber());
        }

        return userRepository.save(user);
    }
}
