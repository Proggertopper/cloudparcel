package com.cloudparcel.backend.user.service;

import com.cloudparcel.backend.user.dto.RegisterRequest;
import com.cloudparcel.backend.user.dto.UserResponse;
import com.cloudparcel.backend.user.entity.Role;
import com.cloudparcel.backend.user.entity.User;
import com.cloudparcel.backend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldRegisterUserSuccessfully(){
        RegisterRequest request = new RegisterRequest("customer123@example.com" , "Password123" , "Mydriy" , "Alex");

        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse userResponse = userService.register(request);

        assertThat(userResponse.email()).isEqualTo(request.email());
        assertThat(userResponse.role()).isEqualTo(Role.CUSTOMER);
        assertThat(userResponse.firstName()).isEqualTo("Alex");
        assertThat(userResponse.lastName()).isEqualTo("Mydriy");

        verify(passwordEncoder).encode(request.password());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldRejectDuplicateEmail(){

        RegisterRequest request = new RegisterRequest("customer123@example.com" , "Password123" , "Mydriy" , "Alex");

        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        assertThatThrownBy(() -> userService.register(request))
                .isInstanceOfSatisfying(
                        ResponseStatusException.class ,
                        exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));

        verify(userRepository , never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }
}
