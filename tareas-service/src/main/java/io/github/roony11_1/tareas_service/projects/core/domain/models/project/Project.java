package io.github.roony11_1.tareas_service.projects.core.domain.models.project;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import io.github.roony11_1.tareas_service.projects.core.domain.models.epic.Epic;
import io.github.roony11_1.tareas_service.projects.core.domain.models.member.ProjectMember;
import io.github.roony11_1.tareas_service.projects.core.domain.models.member.ProjectRole;
import io.github.roony11_1.tareas_service.projects.core.domain.models.milestone.Milestone;
import io.github.roony11_1.tareas_service.projects.core.domain.models.task.Task;
import io.github.roony11_1.tareas_service.projects.core.domain.models.task.TaskPriority;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "projects")
public class Project
{
    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProjectStatus status;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "created_by", nullable = false, updatable = false)
    private UUID createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @OneToMany(mappedBy = "project", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProjectMember> members = new ArrayList<>();

    @OneToMany(mappedBy = "project", fetch = FetchType.EAGER)
    private List<Epic> epics = new ArrayList<>();

    @OneToMany(mappedBy = "project", fetch = FetchType.EAGER)
    private List<Task> tasks = new ArrayList<>();

    @OneToMany(mappedBy = "project", fetch = FetchType.EAGER)
    private List<Milestone> milestones = new ArrayList<>();

    protected Project()
    {
    }

    private Project(
        String name,
        String description,
        LocalDate startDate,
        LocalDate dueDate,
        UUID createdBy)
    {
        this.id = UUID.randomUUID();
        this.name = requireName(name);
        this.description = description;
        validateDates(startDate, dueDate);
        this.startDate = startDate;
        this.dueDate = dueDate;
        this.status = ProjectStatus.PLANNED;
        this.createdBy = Objects.requireNonNull(createdBy, "createdBy is required");
        this.updatedAt = Instant.now();
    }

    public static Project create(
        String name,
        String description,
        LocalDate startDate,
        LocalDate dueDate,
        UUID createdBy)
    {
        return new Project(name, description, startDate, dueDate, createdBy);
    }

    public ProjectMember addMember(UUID userId, ProjectRole role)
    {
        return ProjectMember.create(this, userId, role);
    }

    public ProjectMember addOwner(UUID userId)
    {
        return ProjectMember.owner(this, userId);
    }

    public void update(
        String name,
        String description,
        LocalDate startDate,
        LocalDate dueDate)
    {
        this.name = requireName(name);
        this.description = description;
        validateDates(startDate, dueDate);
        this.startDate = startDate;
        this.dueDate = dueDate;
    }

    public void changeStatus(ProjectStatus status)
    {
        this.status = Objects.requireNonNull(status, "status is required");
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

    public String getName()
    {
        return name;
    }

    public String getDescription()
    {
        return description;
    }

    public ProjectStatus getStatus()
    {
        return status;
    }

    public LocalDate getStartDate()
    {
        return startDate;
    }

    public LocalDate getDueDate()
    {
        return dueDate;
    }

    public UUID getCreatedBy()
    {
        return createdBy;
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

    public List<ProjectMember> getMembers()
    {
        return Collections.unmodifiableList(members);
    }

    public List<Epic> getEpics()
    {
        return Collections.unmodifiableList(epics);
    }

    public List<Task> getTasks()
    {
        return Collections.unmodifiableList(tasks);
    }

    public List<Milestone> getMilestones()
    {
        return Collections.unmodifiableList(milestones);
    }

    public Epic createEpic(String name, String description)
    {
        return Epic.create(this, name, description);
    }

    public Task createTask(
        Epic epic,
        String title,
        String description,
        TaskPriority priority,
        LocalDate startDate,
        LocalDate dueDate)
    {
        return Task.create(this, epic, title, description, priority, startDate, dueDate);
    }

    public Milestone createMilestone(String name, String description, LocalDate dueDate)
    {
        return Milestone.create(this, name, description, dueDate);
    }

    public void addMember(ProjectMember member)
    {
        members.add(member);
    }

    public void addEpic(Epic epic)
    {
        epics.add(epic);
    }

    public void addTask(Task task)
    {
        tasks.add(task);
    }

    public void addMilestone(Milestone milestone)
    {
        milestones.add(milestone);
    }

    private static String requireName(String name)
    {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("name is required");

        return name;
    }

    private static void validateDates(LocalDate startDate, LocalDate dueDate)
    {
        if (startDate != null && dueDate != null && dueDate.isBefore(startDate))
            throw new IllegalArgumentException("dueDate must be greater than or equal to startDate");
    }
}
