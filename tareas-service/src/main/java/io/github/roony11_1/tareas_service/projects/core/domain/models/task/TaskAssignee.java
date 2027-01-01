package io.github.roony11_1.tareas_service.projects.core.domain.models.task;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "task_assignees")
public class TaskAssignee
{
    @EmbeddedId
    private TaskAssigneeId id;

    @MapsId("taskId")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "task_id", nullable = false, updatable = false)
    private Task task;

    @Column(name = "assigned_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant assignedAt;

    protected TaskAssignee()
    {
    }

    private TaskAssignee(Task task, UUID userId)
    {
        this.task = Objects.requireNonNull(task, "task is required");
        Objects.requireNonNull(userId, "userId is required");
        this.id = new TaskAssigneeId(task.getId(), userId);
    }

    public static TaskAssignee create(Task task, UUID userId)
    {
        TaskAssignee assignee = new TaskAssignee(task, userId);
        task.addAssignee(assignee);
        return assignee;
    }

    public TaskAssigneeId getId()
    {
        return id;
    }

    public Task getTask()
    {
        return task;
    }

    public UUID getTaskId()
    {
        return task.getId();
    }

    public UUID getUserId()
    {
        return id.getUserId();
    }

    public Instant getAssignedAt()
    {
        return assignedAt;
    }
}
