package com.bhawna.portfolio.content;

import com.bhawna.portfolio.content.Dtos.SkillGroupDto;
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
@Table(name = "skill_group")
public class SkillGroup implements ContentEntity<SkillGroupDto> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;
    private int sortOrder;

    @ElementCollection
    @CollectionTable(name = "skill_group_skill", joinColumns = @JoinColumn(name = "skill_group_id"))
    @OrderColumn(name = "item_order")
    @Column(name = "content", nullable = false)
    @BatchSize(size = 50)
    private List<String> skills = new ArrayList<>();

    @Override
    public void apply(SkillGroupDto d) {
        name = d.name();
        sortOrder = d.sortOrder();
        ContentEntity.replace(skills, d.skills());
    }

    @Override
    public SkillGroupDto toDto() {
        return new SkillGroupDto(id, name, sortOrder, ContentEntity.copy(skills));
    }

    @Override
    public Long getId() {
        return id;
    }
}
