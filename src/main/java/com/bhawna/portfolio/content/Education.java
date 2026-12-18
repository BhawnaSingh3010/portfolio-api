package com.bhawna.portfolio.content;

import com.bhawna.portfolio.content.Dtos.EducationDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "education")
public class Education implements ContentEntity<EducationDto> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String degree;
    @Column(nullable = false)
    private String institution;
    private String period;
    private String grade;
    private int sortOrder;

    @Override
    public void apply(EducationDto d) {
        degree = d.degree();
        institution = d.institution();
        period = d.period();
        grade = d.grade();
        sortOrder = d.sortOrder();
    }

    @Override
    public EducationDto toDto() {
        return new EducationDto(id, degree, institution, period, grade, sortOrder);
    }

    @Override
    public Long getId() {
        return id;
    }
}
