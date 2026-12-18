package com.bhawna.portfolio.content;

import com.bhawna.portfolio.error.NotFoundException;
import com.bhawna.portfolio.portfolio.PortfolioQueryService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Supplier;

/**
 * Generic CRUD for one content type. Every write evicts the cached public portfolio, so a change made in the
 * admin panel is visible on the site on the next request.
 */
public abstract class CrudService<E extends ContentEntity<D>, D> {

    public static final Sort DISPLAY_ORDER = Sort.by("sortOrder", "id");

    private final JpaRepository<E, Long> repository;
    private final Supplier<E> factory;
    private final String resourceName;

    protected CrudService(JpaRepository<E, Long> repository, Supplier<E> factory, String resourceName) {
        this.repository = repository;
        this.factory = factory;
        this.resourceName = resourceName;
    }

    @Transactional(readOnly = true)
    public List<D> list() {
        return repository.findAll(DISPLAY_ORDER).stream().map(ContentEntity::toDto).toList();
    }

    @Transactional
    @CacheEvict(cacheNames = PortfolioQueryService.CACHE, allEntries = true)
    public D create(D dto) {
        E entity = factory.get();
        entity.apply(dto);
        return repository.save(entity).toDto();
    }

    @Transactional
    @CacheEvict(cacheNames = PortfolioQueryService.CACHE, allEntries = true)
    public D update(Long id, D dto) {
        E entity = repository.findById(id).orElseThrow(() -> new NotFoundException(resourceName, id));
        entity.apply(dto); // dirty checking writes the change on commit
        return entity.toDto();
    }

    @Transactional
    @CacheEvict(cacheNames = PortfolioQueryService.CACHE, allEntries = true)
    public void delete(Long id) {
        E entity = repository.findById(id).orElseThrow(() -> new NotFoundException(resourceName, id));
        repository.delete(entity);
    }
}
