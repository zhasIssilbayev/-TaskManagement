package kz.zhasissilbayev.taskservice.task;

import org.springframework.web.bind.annotation.RequestParam;

public record TaskFilter(
        Long creatorId, Long assignedUserId,
        TaskStatus status, TaskPriority priority,
        Integer pageSize, Integer pageNumber
) {
}
