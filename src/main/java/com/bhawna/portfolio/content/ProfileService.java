package com.bhawna.portfolio.content;

import com.bhawna.portfolio.content.Dtos.ProfileDto;
import com.bhawna.portfolio.error.NotFoundException;
import com.bhawna.portfolio.portfolio.PortfolioQueryService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The profile is a single row, so it gets get/update (upsert) instead of the list-style CRUD. */
@Service
public class ProfileService {

    private final ProfileRepository repository;

    public ProfileService(ProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public ProfileDto get() {
        return repository.findById(Profile.SINGLETON_ID)
                .map(Profile::toDto)
                .orElseThrow(() -> new NotFoundException("Profile", Profile.SINGLETON_ID));
    }

    @Transactional
    @CacheEvict(cacheNames = PortfolioQueryService.CACHE, allEntries = true)
    public ProfileDto update(ProfileDto dto) {
        Profile profile = repository.findById(Profile.SINGLETON_ID).orElseGet(Profile::new);
        profile.apply(dto);
        return repository.save(profile).toDto();
    }
}
