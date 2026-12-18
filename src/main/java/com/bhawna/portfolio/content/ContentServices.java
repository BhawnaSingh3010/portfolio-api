package com.bhawna.portfolio.content;

import com.bhawna.portfolio.content.Dtos.AchievementDto;
import com.bhawna.portfolio.content.Dtos.EducationDto;
import com.bhawna.portfolio.content.Dtos.ExperienceDto;
import com.bhawna.portfolio.content.Dtos.ProjectDto;
import com.bhawna.portfolio.content.Dtos.SkillGroupDto;
import com.bhawna.portfolio.content.Dtos.StatDto;
import org.springframework.stereotype.Service;

/** One CRUD service per content type; all behaviour comes from {@link CrudService}. */
public final class ContentServices {

    private ContentServices() {
    }

    @Service
    public static class StatService extends CrudService<Stat, StatDto> {
        public StatService(StatRepository repository) {
            super(repository, Stat::new, "Stat");
        }
    }

    @Service
    public static class ExperienceService extends CrudService<Experience, ExperienceDto> {
        public ExperienceService(ExperienceRepository repository) {
            super(repository, Experience::new, "Experience");
        }
    }

    @Service
    public static class ProjectService extends CrudService<Project, ProjectDto> {
        public ProjectService(ProjectRepository repository) {
            super(repository, Project::new, "Project");
        }
    }

    @Service
    public static class SkillGroupService extends CrudService<SkillGroup, SkillGroupDto> {
        public SkillGroupService(SkillGroupRepository repository) {
            super(repository, SkillGroup::new, "Skill group");
        }
    }

    @Service
    public static class AchievementService extends CrudService<Achievement, AchievementDto> {
        public AchievementService(AchievementRepository repository) {
            super(repository, Achievement::new, "Achievement");
        }
    }

    @Service
    public static class EducationService extends CrudService<Education, EducationDto> {
        public EducationService(EducationRepository repository) {
            super(repository, Education::new, "Education");
        }
    }
}
