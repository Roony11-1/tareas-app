package io.github.roony11_1.tareas_service.projects.core.domain.models.epic;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import io.github.roony11_1.tareas_service.projects.core.domain.models.project.Project;
import io.github.roony11_1.tareas_service.projects.core.domain.models.task.Task;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "epics")
public class Epic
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

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @OneToMany(mappedBy = "epic", fetch = FetchType.EAGER)
    private List<Task> tasks = new ArrayList<>();

    protected Epic()
    {
    }

    private Epic(Project project, String name, String description)
    {
        this.id = UUID.randomUUID();
        this.project = Objects.requireNonNull(project, "project is required");
        this.name = requireName(name);
        this.description = description;
    }

    public static Epic create(Project project, String name, String description)
    {
        Epic epic = new Epic(project, name, description);
        project.addEpic(epic);
        return epic;
    }

    public void update(String name, String description)
    {
        this.name = requireName(name);
        this.description = description;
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

    public boolean hasActiveTasks()
    {
        return tasks.stream().anyMatch(Task::isActive);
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

    public List<Task> getTasks()
    {
        return Collections.unmodifiableList(tasks);
    }

    public void addTask(Task task)
    {
        tasks.add(task);
    }

    public void removeTask(Task task)
    {
        tasks.remove(task);
    }

    private static String requireName(String name)
    {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("name is required");

        return name;
    }
}
