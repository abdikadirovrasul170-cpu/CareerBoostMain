package kz.careerboost.dto;

public record ResumeResponse(Long id, String title, String fullName, String email,
                             String summary, String skills, String ownerEmail) {}
