package com.bhawna.portfolio.content;

import com.bhawna.portfolio.content.Dtos.StatDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A headline number on the hero, e.g. "100+ / Production REST APIs delivered". */
@Entity
@Table(name = "stat")
public class Stat implements ContentEntity<StatDto> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "stat_value", nullable = false)
    private String value;
    @Column(nullable = false)
    private String label;
    private int sortOrder;

    @Override
    public void apply(StatDto d) {
        value = d.value();
        label = d.label();
        sortOrder = d.sortOrder();
    }

    @Override
    public StatDto toDto() {
        return new StatDto(id, value, label, sortOrder);
    }

    @Override
    public Long getId() {
        return id;
    }
}
