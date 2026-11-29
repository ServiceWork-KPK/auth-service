package ru.kpk.authservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.kpk.authservice.dto.UpdateProfileRequest;
import ru.kpk.authservice.dto.UserProfileResponse;
import ru.kpk.authservice.model.User;
import ru.kpk.authservice.repository.UserRepository;

@RestController
@RequestMapping("/me")
public class UserController {
    private final UserRepository userRepository;

    public UserController (UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<UserProfileResponse> getProfile(@AuthenticationPrincipal User user) {
        UserProfileResponse response = new UserProfileResponse(
                user.getId().toString(),
                user.getEmail(),
                user.getRole().getCode(),
                user.getStatus()
        );
        return ResponseEntity.ok(response);
    }

    @PutMapping
    public ResponseEntity<?> updateProfile(
            @AuthenticationPrincipal User user,
            @RequestBody UpdateProfileRequest request
    ) {
        // Если новый email не null и отличается от текущего
        if (request.getEmail() != null && !request.getEmail().isEmpty()
                && !request.getEmail().equals(user.getEmail())) {

            // Проверка на занятость
            if (userRepository.existsByEmail(request.getEmail())) {
                return ResponseEntity.badRequest().body("Email уже используется");
            }
            user.setEmail(request.getEmail());
            userRepository.save(user);
        }

        return ResponseEntity.ok(toResponse(user));
    }

    private UserProfileResponse toResponse(User user) {
        return new UserProfileResponse(
                user.getId().toString(),
                user.getEmail(),
                user.getRole().getCode(),
                user.getStatus()
        );
    }
}
