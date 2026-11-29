package ru.kpk.authservice.service;

import org.springframework.stereotype.Service;
import ru.kpk.authservice.dto.TeacherApplicationRequest;
import ru.kpk.authservice.dto.TeacherApplicationResponse;
import ru.kpk.authservice.model.*;
import ru.kpk.authservice.repository.RoleRepository;
import ru.kpk.authservice.repository.TeacherApplicationRepository;
import ru.kpk.authservice.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TeacherApplicationService {

    private final TeacherApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public TeacherApplicationService(TeacherApplicationRepository applicationRepository,
                                     UserRepository userRepository, RoleRepository roleRepository) {
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    // Подача заявки пользователем
    public TeacherApplicationResponse createApplication(User user, TeacherApplicationRequest request) {
        if (request.getWorks() == null || request.getWorks().isEmpty()) {
            throw new RuntimeException("Нужно приложить хотя бы одну работу");
        }

        TeacherApplication app = new TeacherApplication();
        app.setUser(user);
        app.setQualification(request.getQualification());
        app.setWorks(request.getWorks());
        app.setStatus(ApplicationStatus.PENDING);
        applicationRepository.save(app);

        return toResponse(app);
    }

    // Список заявок и их статусов для пользователя
    public List<TeacherApplicationResponse> getApplicationsByUser(User user) {
        return applicationRepository.findAllByUserId(user.getId()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // Список заявок для админа
    public List<TeacherApplicationResponse> getAllApplications() {
        return applicationRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // Одобрение заявки
    public TeacherApplicationResponse approve(UUID applicationId, User admin, String comment) {
        TeacherApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Заявка не найдена"));

        if (app.getStatus() != ApplicationStatus.PENDING) {
            throw new RuntimeException("Заявка уже рассмотрена");
        }

        app.setStatus(ApplicationStatus.APPROVED);
        app.setReviewerId(admin.getId());
        app.setDecisionAt(LocalDateTime.now());
        app.setComment(comment);
        applicationRepository.save(app);

        // Меняем роль пользователя на TEACHER
        User applicant = app.getUser();
        Role teacherRole = roleRepository.findByCode(RoleType.TEACHER)
                .orElseThrow(() -> new RuntimeException("Роль TEACHER не найдена"));
        applicant.setRole(teacherRole);
        userRepository.save(applicant);

        return toResponse(app);
    }

    // Отклонение заявки
    public TeacherApplicationResponse reject(UUID applicationId, User admin, String comment) {
        TeacherApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Заявка не найдена"));

        if (app.getStatus() != ApplicationStatus.PENDING) {
            throw new RuntimeException("Заявка уже рассмотрена");
        }

        app.setStatus(ApplicationStatus.REJECTED);
        app.setReviewerId(admin.getId());
        app.setDecisionAt(LocalDateTime.now());
        app.setComment(comment);
        applicationRepository.save(app);

        return toResponse(app);
    }



    private TeacherApplicationResponse toResponse(TeacherApplication app) {
        return new TeacherApplicationResponse(
                app.getId(),
                app.getUser().getEmail(),
                app.getQualification(),
                app.getWorks(),
                app.getStatus(),
                app.getDecisionAt(),
                app.getComment()
        );
    }
}