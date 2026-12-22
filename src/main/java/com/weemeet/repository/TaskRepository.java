package com.weemeet.repository;

import com.weemeet.model.Task;
import com.weemeet.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByUserOrderByTaskNumberAsc(User user);
    List<Task> findAllByOrderByUser_NameAscTaskNumberAsc();
    List<Task> findByUserAndStatusOrderByTaskNumberAsc(User user, Task.Status status);
    List<Task> findByStatusOrderByUser_NameAscTaskNumberAsc(Task.Status status);
}
