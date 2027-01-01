package io.github.roony11_1.tareas_service.projects.core.domain.models.task;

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
import io.github.roony11_1.tareas_service.projects.core.domain.models.project.Project;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "tasks")
public class Task
{
    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "project_id", nullable = false, updatable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "epic_id")
    private Epic epic;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "parent_task_id", updatable = false)
    private Task parentTask;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskPriority priority;

    @Column(name = "start_date")
    private LocalDate startDate;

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

    @OneToMany(mappedBy = "parentTask", fetch = FetchType.EAGER)
    private List<Task> subtasks = new ArrayList<>();

    @OneToMany(mappedBy = "task", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TaskAssignee> assignees = new ArrayList<>();

    protected Task()
    {
    }

    private Task(
        Project project,
        Epic epic,
        Task parentTask,
        String title,
        String description,
        TaskPriority priority,
        LocalDate startDate,
        LocalDate dueDate)
    {
        this.id = UUID.randomUUID();
        this.project = Objects.requireNonNull(project, "project is required");
        validateEpic(project, epic);
        this.epic = epic;
        this.parentTask = parentTask;
        this.title = requireTitle(title);
        this.description = description;
        this.priority = Objects.requireNonNull(priority, "priority is required");
        validateDates(startDate, dueDate);
        this.startDate = startDate;
        this.dueDate = dueDate;
        this.status = TaskStatus.PENDING;
    }

    public static Task create(
        Project project,
        Epic epic,
        String title,
        String description,
        TaskPriority priority,
        LocalDate startDate,
        LocalDate dueDate)
    {
        Task task = new Task(project, epic, null, title, description, priority, startDate, dueDate);
        project.addTask(task);
        if (epic != null)
            epic.addTask(task);
        return task;
    }

    public static Task createSubtask(
        Task parentTask,
        String title,
        String description,
        TaskPriority priority,
        LocalDate startDate,
        LocalDate dueDate)
    {
        Objects.requireNonNull(parentTask, "parentTask is required");

        if (parentTask.isSubtask())
            throw new IllegalArgumentException("Subtasks cannot have subtasks");

        Task subtask = new Task(
            parentTask.project,
            parentTask.epic,
            parentTask,
            title,
            description,
            priority,
            startDate,
            dueDate);
        parentTask.subtasks.add(subtask);
        parentTask.project.addTask(subtask);
        if (parentTask.epic != null)
            parentTask.epic.addTask(subtask);
        return subtask;
    }

    public void update(
        String title,
        String description,
        TaskPriority priority,
        LocalDate startDate,
        LocalDate dueDate,
        Epic epic)
    {
        if (parentTask != null && !sameEntity(epic, this.epic))
            throw new IllegalArgumentException("A subtask inherits the epic from its parent task");

        validateEpic(project, epic);
        this.title = requireTitle(title);
        this.description = description;
        this.priority = Objects.requireNonNull(priority, "priority is required");
        validateDates(startDate, dueDate);
        this.startDate = startDate;
        this.dueDate = dueDate;

        if (!sameEntity(epic, this.epic))
        {
            if (this.epic != null)
                this.epic.removeTask(this);
            this.epic = epic;
            if (epic != null)
                epic.addTask(this);
        }
    }

    public void update(
        String title,
        String description,
        TaskPriority priority,
        LocalDate startDate,
        LocalDate dueDate)
    {
        update(title, description, priority, startDate, dueDate, epic);
    }

    public void changeStatus(TaskStatus newStatus)
    {
        Objects.requireNonNull(newStatus, "status is required");

        if (!canTransitionTo(newStatus))
            throw new IllegalStateException(
                "Invalid task status transition: " + status + " -> " + newStatus);

        this.status = newStatus;
    }

    public boolean canTransitionTo(TaskStatus newStatus)
    {
        if (newStatus == null)
            return false;

        return switch (status)
        {
            case PENDING -> newStatus == TaskStatus.IN_PROGRESS
                || newStatus == TaskStatus.CANCELLED;
            case IN_PROGRESS -> newStatus == TaskStatus.IN_REVIEW
                || newStatus == TaskStatus.PENDING
                || newStatus == TaskStatus.CANCELLED;
            case IN_REVIEW -> newStatus == TaskStatus.COMPLETED
                || newStatus == TaskStatus.IN_PROGRESS
                || newStatus == TaskStatus.CANCELLED;
            case COMPLETED -> newStatus == TaskStatus.IN_PROGRESS;
            case CANCELLED -> newStatus == TaskStatus.PENDING;
        };
    }

    public TaskAssignee assign(UUID userId)
    {
        Objects.requireNonNull(userId, "userId is required");

        for (TaskAssignee assignee : assignees)
        {
            if (assignee.getUserId().equals(userId))
                return assignee;
        }

        return TaskAssignee.create(this, userId);
    }

    public void unassign(UUID userId)
    {
        if (userId == null)
            return;

        assignees.removeIf(assignee -> assignee.getUserId().equals(userId));
    }

    public boolean isAssignedTo(UUID userId)
    {
        return userId != null
            && assignees.stream().anyMatch(assignee -> assignee.getUserId().equals(userId));
    }

    public void delete()
    {
        if (deletedAt != null)
            return;

        Instant now = Instant.now();
        deletedAt = now;
        for (Task subtask : subtasks)
        {
            if (subtask.isActive())
                subtask.deletedAt = now;
        }
    }

    public boolean isActive()
    {
        return deletedAt == null;
    }

    public boolean isDeleted()
    {
        return deletedAt != null;
    }

    public boolean isSubtask()
    {
        return parentTask != null;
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

    public Epic getEpic()
    {
        return epic;
    }

    public UUID getEpicId()
    {
        return epic != null ? epic.getId() : null;
    }

    public Task getParentTask()
    {
        return parentTask;
    }

    public UUID getParentTaskId()
    {
        return parentTask != null ? parentTask.getId() : null;
    }

    public String getTitle()
    {
        return title;
    }

    public String getDescription()
    {
        return description;
    }

    public TaskStatus getStatus()
    {
        return status;
    }

    public TaskPriority getPriority()
    {
        return priority;
    }

    public LocalDate getStartDate()
    {
        return startDate;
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

    public List<Task> getSubtasks()
    {
        return Collections.unmodifiableList(subtasks);
    }

    public List<TaskAssignee> getAssignees()
    {
        return Collections.unmodifiableList(assignees);
    }

    void addAssignee(TaskAssignee assignee)
    {
        assignees.add(assignee);
    }

    private static void validateEpic(Project project, Epic epic)
    {
        if (epic != null && !sameEntity(epic.getProject(), project))
            throw new IllegalArgumentException("epic must belong to the same project");
    }

    private static void validateDates(LocalDate startDate, LocalDate dueDate)
    {
        if (startDate != null && dueDate != null && dueDate.isBefore(startDate))
            throw new IllegalArgumentException("dueDate must be greater than or equal to startDate");
    }

    private static String requireTitle(String title)
    {
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("title is required");

        return title;
    }

    private static boolean sameEntity(Object left, Object right)
    {
        if (left == right)
            return true;

        if (left == null || right == null)
            return false;

        if (left instanceof Project leftProject && right instanceof Project rightProject)
            return leftProject.getId().equals(rightProject.getId());

        if (left instanceof Epic leftEpic && right instanceof Epic rightEpic)
            return leftEpic.getId().equals(rightEpic.getId());

        return false;
    }
}
