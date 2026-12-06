package ru.kpk.authservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.kpk.authservice.model.RoleType;
import ru.kpk.authservice.model.User;
import ru.kpk.authservice.repository.RoleRepository;
import ru.kpk.authservice.repository.UserRepository;

import java.util.UUID;

@RestController
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public AdminUserController(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    // Смена роли админом
    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> changeRole(
            @PathVariable UUID id,
            @RequestParam RoleType newRole
    ) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        user.setRole(roleRepository.findByCode(newRole)
                .orElseThrow(() -> new RuntimeException("Роль не найдена")));
        userRepository.save(user);

        return ResponseEntity.ok("Роль изменена на " + newRole);
    }

    // TODO: ограничить доступ (сейчас открыт для внутренних вызовов из courses-service)
    @GetMapping("/{id}/name")
    public ResponseEntity<String> getUserName(@PathVariable UUID id) {
        return userRepository.findById(id)
                .map(user -> ResponseEntity.ok(user.getEmail()))
                .orElse(ResponseEntity.notFound().build());
    }
}