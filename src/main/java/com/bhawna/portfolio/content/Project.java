package com.bhawna.portfolio.content;

import com.bhawna.portfolio.content.Dtos.MetricDto;
import com.bhawna.portfolio.content.Dtos.ProjectDto;
import jakarta.persistence.Column;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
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
@Table(name = "project")
public class Project implements ContentEntity<ProjectDto> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;
    private String summary;
    private String status;
    private boolean visible = true;
    private int sortOrder;

    @ElementCollection
    @CollectionTable(name = "project_metric", joinColumns = @JoinColumn(name = "project_id"))
    @OrderColumn(name = "item_order")
    @BatchSize(size = 50)
    private List<Metric> metrics = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "project_highlight", joinColumns = @JoinColumn(name = "project_id"))
    @OrderColumn(name = "item_order")
    @Column(name = "content", nullable = false)
    @BatchSize(size = 50)
    private List<String> highlights = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "project_tag", joinColumns = @JoinColumn(name = "project_id"))
    @OrderColumn(name = "item_order")
    @Column(name = "content", nullable = false)
    @BatchSize(size = 50)
    private List<String> tags = new ArrayList<>();

    @Override
    public void apply(ProjectDto d) {
        title = d.title();
        summary = d.summary();
        status = d.status();
        visible = d.visible();
        sortOrder = d.sortOrder();
        ContentEntity.replace(metrics, d.metrics() == null ? null
                : d.metrics().stream().map(m -> new Metric(m.value(), m.label())).toList());
        ContentEntity.replace(highlights, d.highlights());
        ContentEntity.replace(tags, d.tags());
    }

    @Override
    public ProjectDto toDto() {
        return new ProjectDto(id, title, summary, status, visible, sortOrder,
                metrics.stream().map(m -> new MetricDto(m.value, m.label)).toList(),
                ContentEntity.copy(highlights), ContentEntity.copy(tags));
    }

    @Override
    public Long getId() {
        return id;
    }

    /** An impact figure shown on the project card, e.g. "-30% / onboarding time". */
    @Embeddable
    public static class Metric {

        @Column(name = "metric_value", nullable = false)
        private String value;
        @Column(nullable = false)
        private String label;

        protected Metric() {
        }

        Metric(String value, String label) {
            this.value = value;
            this.label = label;
        }
    }
}
