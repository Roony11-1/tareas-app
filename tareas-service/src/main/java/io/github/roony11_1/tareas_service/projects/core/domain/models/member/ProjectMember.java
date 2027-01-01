package io.github.roony11_1.tareas_service.projects.core.domain.models.member;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import io.github.roony11_1.tareas_service.projects.core.domain.models.project.Project;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "project_members",
    uniqueConstraints = @UniqueConstraint(columnNames = {"project_id", "user_id"}))
public class ProjectMember
{
    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "project_id", nullable = false, updatable = false)
    private Project project;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProjectRole role;

    @Column(name = "joined_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant joinedAt;

    @Column(name = "removed_at")
    private Instant removedAt;

    protected ProjectMember()
    {
    }

    private ProjectMember(Project project, UUID userId, ProjectRole role)
    {
        this.id = UUID.randomUUID();
        this.project = Objects.requireNonNull(project, "project is required");
        this.userId = Objects.requireNonNull(userId, "userId is required");
        this.role = Objects.requireNonNull(role, "role is required");
    }

    public static ProjectMember create(Project project, UUID userId, ProjectRole role)
    {
        ProjectMember member = new ProjectMember(project, userId, role);
        project.addMember(member);
        return member;
    }

    public static ProjectMember owner(Project project, UUID userId)
    {
        return create(project, userId, ProjectRole.OWNER);
    }

    public void changeRole(ProjectRole role)
    {
        this.role = Objects.requireNonNull(role, "role is required");
    }

    public void remove()
    {
        if (removedAt == null)
            removedAt = Instant.now();
    }

    public boolean isActive()
    {
        return removedAt == null;
    }

    public boolean isOwner()
    {
        return role == ProjectRole.OWNER;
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

    public UUID getUserId()
    {
        return userId;
    }

    public ProjectRole getRole()
    {
        return role;
    }

    public Instant getJoinedAt()
    {
        return joinedAt;
    }

    public Instant getRemovedAt()
    {
        return removedAt;
    }
}
