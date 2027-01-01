package io.github.roony11_1.tareas_service.projects.core.domain.models.task;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class TaskAssigneeId implements Serializable
{
    @Column(name = "task_id", nullable = false, updatable = false)
    private UUID taskId;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    protected TaskAssigneeId()
    {
    }

    public TaskAssigneeId(UUID taskId, UUID userId)
    {
        this.taskId = Objects.requireNonNull(taskId, "taskId is required");
        this.userId = Objects.requireNonNull(userId, "userId is required");
    }

    public UUID getTaskId()
    {
        return taskId;
    }

    public UUID getUserId()
    {
        return userId;
    }

    @Override
    public boolean equals(Object other)
    {
        if (this == other)
            return true;

        if (!(other instanceof TaskAssigneeId that))
            return false;

        return Objects.equals(taskId, that.taskId)
            && Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(taskId, userId);
    }
}
