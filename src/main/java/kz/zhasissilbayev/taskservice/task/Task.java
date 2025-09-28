package kz.zhasissilbayev.taskservice.task;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class Task{
    @Null
    private Long id;
    @NotNull
    private Long creatorId;
    private Long assignedUserId;
    private TaskStatus status;
    private LocalDateTime createDateTime;
    @NotNull
    @Future
    private LocalDateTime deadlineDateTime;
    private LocalDateTime doneDateTime;
    @NotNull
    private TaskPriority priority;
}
