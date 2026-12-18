package com.bhawna.portfolio.content;

import com.bhawna.portfolio.content.Dtos.AchievementDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "achievement")
public class Achievement implements ContentEntity<AchievementDto> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;
    private String description;
    private String icon;
    private int sortOrder;

    @Override
    public void apply(AchievementDto d) {
        title = d.title();
        description = d.description();
        icon = d.icon();
        sortOrder = d.sortOrder();
    }

    @Override
    public AchievementDto toDto() {
        return new AchievementDto(id, title, description, icon, sortOrder);
    }

    @Override
    public Long getId() {
        return id;
    }
}
