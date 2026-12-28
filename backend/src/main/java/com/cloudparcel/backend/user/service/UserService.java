package com.cloudparcel.backend.user.service;

import com.cloudparcel.backend.user.dto.RegisterRequest;
import com.cloudparcel.backend.user.dto.UserResponse;
import com.cloudparcel.backend.user.entity.User;
import com.cloudparcel.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse register(RegisterRequest request){
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if(userRepository.existsByEmail(email)){
            throw new ResponseStatusException(HttpStatus.CONFLICT , "Email is already registered");
        }

        if(request.password().getBytes(StandardCharsets.UTF_8).length > 72){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST , "Password exceeds BCrypt byte limit");
        }

        User user = new User(email , passwordEncoder.encode(request.password()) , request.firstName().trim() , request.lastName().trim());

        User savedUser = userRepository.save(user);

        return new UserResponse(savedUser.getId() , savedUser.getEmail() , savedUser.getFirstName() , savedUser.getLastName() , savedUser.getRole() , savedUser.getCreatedAt());
    }
}
