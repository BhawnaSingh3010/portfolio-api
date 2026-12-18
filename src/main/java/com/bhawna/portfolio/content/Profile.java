package com.bhawna.portfolio.content;

import com.bhawna.portfolio.content.Dtos.ProfileDto;
import jakarta.persistence.Column;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** The single profile row (id 1): hero, about and contact details. */
@Entity
@Table(name = "profile")
public class Profile {

    public static final long SINGLETON_ID = 1L;

    @Id
    private Long id = SINGLETON_ID;

    @Column(nullable = false)
    private String fullName;
    @Column(nullable = false)
    private String headline;
    private String statusText;
    private String heroLead;
    private String about;
    private String focus;
    private String location;
    private String email;
    private String linkedinUrl;
    private String githubUrl;
    private String experienceYears;
    private boolean openToWork = true;
    private Instant updatedAt;

    @ElementCollection
    @CollectionTable(name = "profile_typed_phrase", joinColumns = @JoinColumn(name = "profile_id"))
    @OrderColumn(name = "item_order")
    @Column(name = "content", nullable = false)
    private List<String> typedPhrases = new ArrayList<>();

    @PrePersist
    @PreUpdate
    void touch() {
        updatedAt = Instant.now();
    }

    public void apply(ProfileDto d) {
        fullName = d.fullName();
        headline = d.headline();
        statusText = d.statusText();
        heroLead = d.heroLead();
        about = d.about();
        focus = d.focus();
        location = d.location();
        email = d.email();
        linkedinUrl = d.linkedinUrl();
        githubUrl = d.githubUrl();
        experienceYears = d.experienceYears();
        openToWork = d.openToWork();
        ContentEntity.replace(typedPhrases, d.typedPhrases());
        touch(); // a change only inside the element collection does not fire @PreUpdate
    }

    public ProfileDto toDto() {
        return new ProfileDto(fullName, headline, statusText, heroLead, about, focus, location, email,
                linkedinUrl, githubUrl, experienceYears, openToWork, ContentEntity.copy(typedPhrases));
    }

    public Long getId() {
        return id;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
