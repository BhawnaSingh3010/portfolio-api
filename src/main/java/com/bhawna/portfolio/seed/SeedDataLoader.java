package com.bhawna.portfolio.seed;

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
import com.bhawna.portfolio.content.Profile;
import com.bhawna.portfolio.content.ProfileRepository;
import com.bhawna.portfolio.content.ProfileService;
import com.bhawna.portfolio.resume.ResumeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * On first start (empty database) loads the initial content from classpath:seed/portfolio.json and the resume from
 * classpath:seed/resume.pdf. After that the database is the source of truth and the admin panel edits it.
 */
@Component
@ConditionalOnProperty(name = "portfolio.seed.enabled", havingValue = "true", matchIfMissing = true)
public class SeedDataLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedDataLoader.class);

    record Seed(ProfileDto profile, List<StatDto> stats, List<ExperienceDto> experience, List<ProjectDto> projects,
                List<SkillGroupDto> skillGroups, List<AchievementDto> achievements, List<EducationDto> education) {
    }

    private final JsonMapper jsonMapper;
    private final ProfileRepository profileRepository;
    private final ProfileService profiles;
    private final StatService stats;
    private final ExperienceService experience;
    private final ProjectService projects;
    private final SkillGroupService skillGroups;
    private final AchievementService achievements;
    private final EducationService education;
    private final ResumeService resume;

    public SeedDataLoader(JsonMapper jsonMapper, ProfileRepository profileRepository, ProfileService profiles,
                          StatService stats, ExperienceService experience, ProjectService projects,
                          SkillGroupService skillGroups, AchievementService achievements,
                          EducationService education, ResumeService resume) {
        this.jsonMapper = jsonMapper;
        this.profileRepository = profileRepository;
        this.profiles = profiles;
        this.stats = stats;
        this.experience = experience;
        this.projects = projects;
        this.skillGroups = skillGroups;
        this.achievements = achievements;
        this.education = education;
        this.resume = resume;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws IOException {
        if (profileRepository.existsById(Profile.SINGLETON_ID)) {
            return;
        }
        Seed seed;
        try (InputStream in = new ClassPathResource("seed/portfolio.json").getInputStream()) {
            seed = jsonMapper.readValue(in, Seed.class);
        }
        profiles.update(seed.profile());
        seed.stats().forEach(stats::create);
        seed.experience().forEach(experience::create);
        seed.projects().forEach(projects::create);
        seed.skillGroups().forEach(skillGroups::create);
        seed.achievements().forEach(achievements::create);
        seed.education().forEach(education::create);

        ClassPathResource pdf = new ClassPathResource("seed/resume.pdf");
        if (pdf.exists()) {
            try (InputStream in = pdf.getInputStream()) {
                resume.upload("Bhawna_Singh_Resume.pdf", in.readAllBytes());
            }
        }
        log.info("Seeded the portfolio content from classpath:seed/");
    }
}
