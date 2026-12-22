package com.weemeet.repository;

import com.weemeet.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskStatusRepository extends JpaRepository<TaskStatus, Long> {
    List<TaskStatus> findAllByOrderByDisplayOrderAsc();
    TaskStatus findByCode(String code);
}
