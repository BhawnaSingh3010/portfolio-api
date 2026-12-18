package com.bhawna.portfolio.portfolio;

import com.bhawna.portfolio.content.Dtos.AchievementDto;
import com.bhawna.portfolio.content.Dtos.EducationDto;
import com.bhawna.portfolio.content.Dtos.ExperienceDto;
import com.bhawna.portfolio.content.Dtos.ProfileDto;
import com.bhawna.portfolio.content.Dtos.ProjectDto;
import com.bhawna.portfolio.content.Dtos.SkillGroupDto;
import com.bhawna.portfolio.content.Dtos.StatDto;
import com.bhawna.portfolio.resume.ResumeInfo;

import java.time.Instant;
import java.util.List;

/** Everything the public site needs, in one response, so the page makes a single API call. */
public record PortfolioResponse(
        ProfileDto profile,
        List<StatDto> stats,
        List<ExperienceDto> experience,
        List<ProjectDto> projects,
        List<SkillGroupDto> skillGroups,
        List<AchievementDto> achievements,
        List<EducationDto> education,
        ResumeInfo resume,
        Instant updatedAt) {
}
