package com.bhawna.portfolio.content;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request and response bodies for the portfolio content. The same record is used for reads and writes;
 * an {@code id} sent by a client is ignored, the path variable decides which row changes.
 */
public final class Dtos {

    private Dtos() {
    }

    private static final String HTTPS_URL = "^$|^https://\\S+$";

    public record ProfileDto(
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Size(max = 200) String headline,
            @Size(max = 160) String statusText,
            @Size(max = 1000) String heroLead,
            @Size(max = 4000) String about,
            @Size(max = 160) String focus,
            @Size(max = 120) String location,
            @Email @Size(max = 160) String email,
            @Pattern(regexp = HTTPS_URL, message = "must be an https:// URL") @Size(max = 300) String linkedinUrl,
            @Pattern(regexp = HTTPS_URL, message = "must be an https:// URL") @Size(max = 300) String githubUrl,
            @Size(max = 20) String experienceYears,
            boolean openToWork,
            @Size(max = 10) List<@NotBlank @Size(max = 120) String> typedPhrases) {
    }

    public record StatDto(
            Long id,
            @NotBlank @Size(max = 40) String value,
            @NotBlank @Size(max = 120) String label,
            int sortOrder) {
    }

    public record ExperienceDto(
            Long id,
            @NotBlank @Size(max = 160) String title,
            @NotBlank @Size(max = 160) String company,
            @Size(max = 120) String location,
            @Size(max = 60) String period,
            int sortOrder,
            @Size(max = 15) List<@NotBlank @Size(max = 1000) String> bullets) {
    }

    public record MetricDto(
            @NotBlank @Size(max = 30) String value,
            @NotBlank @Size(max = 80) String label) {
    }

    public record ProjectDto(
            Long id,
            @NotBlank @Size(max = 160) String title,
            @Size(max = 2000) String summary,
            @Size(max = 40) String status,
            boolean visible,
            int sortOrder,
            @Size(max = 4) List<@Valid MetricDto> metrics,
            @Size(max = 10) List<@NotBlank @Size(max = 1000) String> highlights,
            @Size(max = 15) List<@NotBlank @Size(max = 60) String> tags) {
    }

    public record SkillGroupDto(
            Long id,
            @NotBlank @Size(max = 80) String name,
            int sortOrder,
            @Size(max = 30) List<@NotBlank @Size(max = 80) String> skills) {
    }

    public record AchievementDto(
            Long id,
            @NotBlank @Size(max = 160) String title,
            @Size(max = 1000) String description,
            @Size(max = 16) String icon,
            int sortOrder) {
    }

    public record EducationDto(
            Long id,
            @NotBlank @Size(max = 160) String degree,
            @NotBlank @Size(max = 200) String institution,
            @Size(max = 60) String period,
            @Size(max = 60) String grade,
            int sortOrder) {
    }
}
