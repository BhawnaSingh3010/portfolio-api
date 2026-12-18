package com.bhawna.portfolio.portfolio;

import com.bhawna.portfolio.content.AchievementRepository;
import com.bhawna.portfolio.content.ContentEntity;
import com.bhawna.portfolio.content.CrudService;
import com.bhawna.portfolio.content.EducationRepository;
import com.bhawna.portfolio.content.ExperienceRepository;
import com.bhawna.portfolio.content.Profile;
import com.bhawna.portfolio.content.ProfileRepository;
import com.bhawna.portfolio.content.ProjectRepository;
import com.bhawna.portfolio.content.SkillGroupRepository;
import com.bhawna.portfolio.content.StatRepository;
import com.bhawna.portfolio.error.NotFoundException;
import com.bhawna.portfolio.resume.ResumeService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Builds the public portfolio read model. The result is cached (read-heavy, rarely written) and evicted by every
 * admin write, so visitors get an in-memory response and editors still see their change immediately.
 */
@Service
public class PortfolioQueryService {

    public static final String CACHE = "portfolio";

    private final ProfileRepository profiles;
    private final StatRepository stats;
    private final ExperienceRepository experience;
    private final ProjectRepository projects;
    private final SkillGroupRepository skillGroups;
    private final AchievementRepository achievements;
    private final EducationRepository education;
    private final ResumeService resume;

    public PortfolioQueryService(ProfileRepository profiles, StatRepository stats, ExperienceRepository experience,
                                 ProjectRepository projects, SkillGroupRepository skillGroups,
                                 AchievementRepository achievements, EducationRepository education,
                                 ResumeService resume) {
        this.profiles = profiles;
        this.stats = stats;
        this.experience = experience;
        this.projects = projects;
        this.skillGroups = skillGroups;
        this.achievements = achievements;
        this.education = education;
        this.resume = resume;
    }

    @Cacheable(CACHE)
    @Transactional(readOnly = true)
    public PortfolioResponse getPortfolio() {
        Profile profile = profiles.findById(Profile.SINGLETON_ID)
                .orElseThrow(() -> new NotFoundException("Profile", Profile.SINGLETON_ID));
        return new PortfolioResponse(
                profile.toDto(),
                dtos(stats.findAll(CrudService.DISPLAY_ORDER)),
                dtos(experience.findAll(CrudService.DISPLAY_ORDER)),
                dtos(projects.findAllByVisibleTrue(CrudService.DISPLAY_ORDER)),
                dtos(skillGroups.findAll(CrudService.DISPLAY_ORDER)),
                dtos(achievements.findAll(CrudService.DISPLAY_ORDER)),
                dtos(education.findAll(CrudService.DISPLAY_ORDER)),
                resume.info(),
                Instant.now()); // the cache is rebuilt after every write, so this is when the content last changed
    }

    private static <D> List<D> dtos(List<? extends ContentEntity<D>> entities) {
        return entities.stream().map(ContentEntity::toDto).toList();
    }
}
