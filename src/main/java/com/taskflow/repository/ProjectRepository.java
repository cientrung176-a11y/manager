package com.taskflow.repository;
import com.taskflow.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface ProjectRepository extends JpaRepository<Project, Long> {
    Page<Project> findByOwnerId(Long ownerId, Pageable pageable);
    @Query("SELECT COUNT(t) FROM Task t WHERE t.project.id = :id AND t.isDeleted = false")
    long countActiveTasks(@Param("id") Long projectId);
}
