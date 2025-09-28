package kz.zhasissilbayev.taskservice.task;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<TaskEntity, Long> {
    List<TaskEntity> findAllByAssignedUserIdAndStatus(long userId, TaskStatus taskStatus);

    @Query("""
        select t from TaskEntity t
            where (:creatorId is null or t.creatorId = :creatorId)
                and (:assignedUserId is null or t.assignedUserId = :assignedUserId)
                and (:status is null or t.status = :status)
    """)
    List<TaskEntity> findAllByFilter(
            @Param("creatorId") Long creatorId,
            @Param("assignedUserId") Long assignedUserId,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            @Param("pageable")  Pageable pageable
    );
}
