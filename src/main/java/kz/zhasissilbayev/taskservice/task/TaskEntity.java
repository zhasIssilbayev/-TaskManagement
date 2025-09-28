package kz.zhasissilbayev.taskservice.task;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "tasks")
public class TaskEntity {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "creator_id")
    private Long creatorId;
    @Column(name = "assigned_user_id")
    private Long assignedUserId;
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private TaskStatus status;
    @Column(name = "create_date_time")
    private LocalDateTime createDateTime;
    @Column(name = "deadline_date_time")
    private LocalDateTime deadlineDateTime;
    private LocalDateTime doneDateTime;
    @Column(name = "priority")
    @Enumerated(EnumType.STRING)
    private TaskPriority priority;
}
