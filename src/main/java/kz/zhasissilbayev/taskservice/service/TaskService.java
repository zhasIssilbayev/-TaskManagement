package kz.zhasissilbayev.taskservice.service;

import kz.zhasissilbayev.taskservice.task.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class TaskService {
    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    private TaskRepository repository;
    private TaskMapper mapper;

    public TaskService(TaskRepository repository, TaskMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public Task getTask(long id) {
       TaskEntity task = repository.findById(id).orElseThrow(() -> new NoSuchElementException("Not found task with id=" + id));
        return mapper.toDomain(task);
    }

    public List<Task> getAllByFilter(TaskFilter filter) {
        int pageSize = filter.pageSize() != null
                ? filter.pageSize() : 10;
        int pageNumber = filter.pageNumber() != null
                ? filter.pageNumber() : 0;

        var pageable = Pageable
                .ofSize(pageSize)
                .withPage(pageNumber);

        List<TaskEntity> allTasks = repository.findAllByFilter(
                filter.creatorId(),
                filter.assignedUserId(),
                filter.status(),
                filter.priority(),
                pageable
        );

        return allTasks.stream()
                .map(t -> mapper.toDomain(t))
                .toList();
    }

    public Task createTask(Task task) {
        if (task.getId() != null)
            throw new IllegalArgumentException("Id should be empty");

        if (task.getStatus() != null)
            throw new IllegalStateException("Status should be empty");

        TaskEntity taskEntity = mapper.toEntity(task);
        taskEntity.setStatus(TaskStatus.CREATED);
        taskEntity = repository.save(taskEntity);

        return mapper.toDomain(taskEntity);
    }

    public Task updateTask(Long id, Task task) {
        if (task.getId() != null)
            throw new IllegalArgumentException("Id should be empty");

        TaskEntity curTaskEntity = repository.findById(id).orElseThrow(() -> new NoSuchElementException("Not found task with id=" + id));

        if (curTaskEntity.getStatus() == TaskStatus.DONE) {
            if (task.getStatus() != TaskStatus.IN_PROGRESS){
                throw new IllegalStateException("Done tasks can only be changed to IN_PROGRESS status");
            }

            boolean otherFieldsEquals = task.getCreatorId().equals(curTaskEntity.getCreatorId())
                    && task.getAssignedUserId().equals(curTaskEntity.getAssignedUserId())
                    && task.getCreateDateTime().equals(curTaskEntity.getCreateDateTime())
                    && task.getDeadlineDateTime().equals(curTaskEntity.getDeadlineDateTime())
                    && task.getDoneDateTime().equals(curTaskEntity.getDoneDateTime())
                    && task.getPriority() == curTaskEntity.getPriority();

            if(!otherFieldsEquals){
                throw new IllegalStateException("Done tasks can change only status");
            }
        }

        TaskEntity taskEntity = mapper.toEntity(task);
        taskEntity.setId(curTaskEntity.getId());
        taskEntity = repository.save(taskEntity);

        return mapper.toDomain(taskEntity);
    }

    public Task deleteTask(Long id) {
        TaskEntity curTaskEntity = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Not found task with id=" + id));

        repository.deleteById(id);

        return mapper.toDomain(curTaskEntity);
    }

    public Task startTask(Long id) {
        TaskEntity curTaskEntity = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Not found task with id=" + id));

        if (curTaskEntity.getAssignedUserId() == null)
            throw new IllegalStateException("Assigment userId is empty");

        if (curTaskEntity.getStatus() != TaskStatus.CREATED)
            throw new IllegalStateException("Cannot start task at status: " + curTaskEntity.getStatus());

        List<TaskEntity> tasksInProgress = repository.findAllByAssignedUserIdAndStatus(curTaskEntity.getAssignedUserId(), TaskStatus.IN_PROGRESS);

        if (tasksInProgress.size() > 4)
            throw new IllegalStateException("User have more than 4 active tasks");

        curTaskEntity.setStatus(TaskStatus.IN_PROGRESS);
        curTaskEntity = repository.save(curTaskEntity);

        return mapper.toDomain(curTaskEntity);
    }

    public Task completeTask(Long id) {
        TaskEntity curTaskEntity = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Not found task with id=" + id));

        if (curTaskEntity.getAssignedUserId() == null)
            throw new IllegalStateException("Assigment userId is empty");

        if (curTaskEntity.getDeadlineDateTime() == null)
            throw new IllegalStateException("Deadline date time is empty");

        if (curTaskEntity.getStatus() != TaskStatus.IN_PROGRESS)
            throw new IllegalStateException("Cannot complete task at status: " + curTaskEntity.getStatus());

        curTaskEntity.setDoneDateTime(LocalDateTime.now());
        curTaskEntity.setStatus(TaskStatus.DONE);
        curTaskEntity = repository.save(curTaskEntity);

        return mapper.toDomain(curTaskEntity);
    }
}
