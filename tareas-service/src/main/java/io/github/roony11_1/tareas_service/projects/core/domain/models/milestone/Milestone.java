package io.github.roony11_1.tareas_service.projects.core.domain.models.milestone;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import io.github.roony11_1.tareas_service.projects.core.domain.models.project.Project;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "milestones")
public class Milestone
{
    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "project_id", nullable = false, updatable = false)
    private Project project;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected Milestone()
    {
    }

    private Milestone(Project project, String name, String description, LocalDate dueDate)
    {
        this.id = UUID.randomUUID();
        this.project = Objects.requireNonNull(project, "project is required");
        this.name = requireName(name);
        this.description = description;
        this.dueDate = dueDate;
    }

    public static Milestone create(
        Project project,
        String name,
        String description,
        LocalDate dueDate)
    {
        Milestone milestone = new Milestone(project, name, description, dueDate);
        project.addMilestone(milestone);
        return milestone;
    }

    public void update(String name, String description, LocalDate dueDate)
    {
        this.name = requireName(name);
        this.description = description;
        this.dueDate = dueDate;
    }

    public void delete()
    {
        if (deletedAt == null)
            deletedAt = Instant.now();
    }

    public boolean isActive()
    {
        return deletedAt == null;
    }

    public boolean isDeleted()
    {
        return deletedAt != null;
    }

    public UUID getId()
    {
        return id;
    }

    public Project getProject()
    {
        return project;
    }

    public UUID getProjectId()
    {
        return project.getId();
    }

    public String getName()
    {
        return name;
    }

    public String getDescription()
    {
        return description;
    }

    public LocalDate getDueDate()
    {
        return dueDate;
    }

    public Instant getCreatedAt()
    {
        return createdAt;
    }

    public Instant getUpdatedAt()
    {
        return updatedAt;
    }

    public Instant getDeletedAt()
    {
        return deletedAt;
    }

    private static String requireName(String name)
    {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("name is required");

        return name;
    }
}
