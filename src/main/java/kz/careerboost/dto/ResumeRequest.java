package kz.careerboost.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResumeRequest(
    @NotBlank @Size(max = 150) String title,
    @NotBlank @Size(max = 150) String fullName,
    @Email @Size(max = 255) String email,
    @Size(max = 3000) String summary,
    @Size(max = 3000) String skills
) {}
