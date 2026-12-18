package com.bhawna.portfolio.content;

import com.bhawna.portfolio.content.Dtos.ExperienceDto;
import jakarta.persistence.Column;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "experience")
public class Experience implements ContentEntity<ExperienceDto> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;
    @Column(nullable = false)
    private String company;
    private String location;
    private String period;
    private int sortOrder;

    // @BatchSize loads the bullets of all listed roles in one query instead of one per role (no N+1).
    @ElementCollection
    @CollectionTable(name = "experience_bullet", joinColumns = @JoinColumn(name = "experience_id"))
    @OrderColumn(name = "item_order")
    @Column(name = "content", nullable = false)
    @BatchSize(size = 50)
    private List<String> bullets = new ArrayList<>();

    @Override
    public void apply(ExperienceDto d) {
        title = d.title();
        company = d.company();
        location = d.location();
        period = d.period();
        sortOrder = d.sortOrder();
        ContentEntity.replace(bullets, d.bullets());
    }

    @Override
    public ExperienceDto toDto() {
        return new ExperienceDto(id, title, company, location, period, sortOrder, ContentEntity.copy(bullets));
    }

    @Override
    public Long getId() {
        return id;
    }
}
