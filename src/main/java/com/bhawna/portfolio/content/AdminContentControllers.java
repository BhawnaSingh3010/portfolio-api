package com.bhawna.portfolio.content;

import com.bhawna.portfolio.content.ContentServices.AchievementService;
import com.bhawna.portfolio.content.ContentServices.EducationService;
import com.bhawna.portfolio.content.ContentServices.ExperienceService;
import com.bhawna.portfolio.content.ContentServices.ProjectService;
import com.bhawna.portfolio.content.ContentServices.SkillGroupService;
import com.bhawna.portfolio.content.ContentServices.StatService;
import com.bhawna.portfolio.content.Dtos.AchievementDto;
import com.bhawna.portfolio.content.Dtos.EducationDto;
import com.bhawna.portfolio.content.Dtos.ExperienceDto;
import com.bhawna.portfolio.content.Dtos.ProfileDto;
import com.bhawna.portfolio.content.Dtos.ProjectDto;
import com.bhawna.portfolio.content.Dtos.SkillGroupDto;
import com.bhawna.portfolio.content.Dtos.StatDto;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Admin API under /api/v1/admin. Every route here requires an admin JWT (see SecurityConfig). */
public final class AdminContentControllers {

    private AdminContentControllers() {
    }

    public static final String BASE = "/api/v1/admin";

    @RestController
    @RequestMapping(BASE + "/profile")
    public static class ProfileController {
        private final ProfileService service;

        public ProfileController(ProfileService service) {
            this.service = service;
        }

        @GetMapping
        public ProfileDto get() {
            return service.get();
        }

        @PutMapping
        public ProfileDto update(@Valid @RequestBody ProfileDto dto) {
            return service.update(dto);
        }
    }

    @RestController
    @RequestMapping(BASE + "/stats")
    public static class StatController extends CrudController<StatDto> {
        public StatController(StatService service) {
            super(service);
        }
    }

    @RestController
    @RequestMapping(BASE + "/experience")
    public static class ExperienceController extends CrudController<ExperienceDto> {
        public ExperienceController(ExperienceService service) {
            super(service);
        }
    }

    @RestController
    @RequestMapping(BASE + "/projects")
    public static class ProjectController extends CrudController<ProjectDto> {
        public ProjectController(ProjectService service) {
            super(service);
        }
    }

    @RestController
    @RequestMapping(BASE + "/skill-groups")
    public static class SkillGroupController extends CrudController<SkillGroupDto> {
        public SkillGroupController(SkillGroupService service) {
            super(service);
        }
    }

    @RestController
    @RequestMapping(BASE + "/achievements")
    public static class AchievementController extends CrudController<AchievementDto> {
        public AchievementController(AchievementService service) {
            super(service);
        }
    }

    @RestController
    @RequestMapping(BASE + "/education")
    public static class EducationController extends CrudController<EducationDto> {
        public EducationController(EducationService service) {
            super(service);
        }
    }
}
