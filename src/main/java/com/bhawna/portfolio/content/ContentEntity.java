package com.bhawna.portfolio.content;

import java.util.Collection;
import java.util.List;

/**
 * An editable portfolio entity that maps to and from its DTO. Keeping the mapping on the entity lets one generic
 * {@link CrudService} and {@link CrudController} serve every content type.
 */
public interface ContentEntity<D> {

    Long getId();

    /** Copies the editable fields of the DTO onto this entity (the id is never taken from the client). */
    void apply(D dto);

    D toDto();

    /** Replaces a JPA-managed collection's contents in place, so Hibernate tracks the change instead of the reference. */
    static <T> void replace(Collection<T> target, Collection<? extends T> source) {
        target.clear();
        if (source != null) {
            target.addAll(source);
        }
    }

    static <T> List<T> copy(Collection<T> source) {
        return List.copyOf(source);
    }
}
