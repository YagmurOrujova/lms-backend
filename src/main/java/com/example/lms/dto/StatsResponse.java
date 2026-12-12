package com.example.lms.dto;

public record StatsResponse(
        long totalUsers,
        long totalCourses,
        long totalEnrollments,
        long totalReviews
) {
}