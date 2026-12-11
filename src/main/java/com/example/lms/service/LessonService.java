package com.example.lms.service;

import com.example.lms.config.SecurityUtils;
import com.example.lms.dto.LessonRequest;
import com.example.lms.dto.LessonResponse;
import com.example.lms.entity.Lesson;
import com.example.lms.entity.Section;
import com.example.lms.enums.Role;
import com.example.lms.repository.EnrollmentRepository;
import com.example.lms.repository.LessonRepository;
import com.example.lms.repository.SectionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LessonService {

    private final LessonRepository lessonRepository;
    private final SectionRepository sectionRepository;
    private final EnrollmentRepository enrollmentRepository;

    public LessonService(LessonRepository lessonRepository,
                         SectionRepository sectionRepository,
                         EnrollmentRepository enrollmentRepository) {
        this.lessonRepository = lessonRepository;
        this.sectionRepository = sectionRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional
    public LessonResponse create(Long sectionId, LessonRequest request) {
        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Section not found"));

        Long ownerId = section.getCourse().getTeacher().getId();
        if (!ownerId.equals(SecurityUtils.getCurrentUserId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only edit your own courses");
        }

        int nextOrder = (int) lessonRepository.countBySectionId(sectionId) + 1;

        Lesson lesson = Lesson.builder()
                .title(request.title())
                .content(request.content())
                .videoUrl(request.videoUrl())
                .orderIndex(nextOrder)
                .section(section)
                .build();

        return toResponse(lessonRepository.save(lesson));
    }

    @Transactional(readOnly = true)
    public List<LessonResponse> getBySection(Long sectionId) {
        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Section not found"));

        Long courseId = section.getCourse().getId();
        Long userId = SecurityUtils.getCurrentUserId();

        boolean isCourseTeacher = section.getCourse().getTeacher().getId().equals(userId);
        boolean isAdmin = SecurityUtils.hasRole(Role.ADMIN);
        boolean isEnrolled = enrollmentRepository.existsByStudentIdAndCourseId(userId, courseId);

        if (!isCourseTeacher && !isAdmin && !isEnrolled) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Enroll in this course to view its lessons");
        }

        return lessonRepository.findBySectionIdOrderByOrderIndexAsc(sectionId).stream()
                .map(this::toResponse)
                .toList();
    }

    private LessonResponse toResponse(Lesson lesson) {
        return new LessonResponse(
                lesson.getId(),
                lesson.getTitle(),
                lesson.getContent(),
                lesson.getVideoUrl(),
                lesson.getOrderIndex(),
                lesson.getSection().getId()
        );
    }
}