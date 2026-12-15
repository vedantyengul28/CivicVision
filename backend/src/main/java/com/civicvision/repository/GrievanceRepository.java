// backend/src/main/java/com/CivicVision/repository/GrievanceRepository.java
package com.civicvision.repository;

import com.civicvision.dto.ChartData;
import com.civicvision.model.Grievance;
import com.civicvision.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GrievanceRepository extends JpaRepository<Grievance, Long> {
    // List<Grievance> findByUserId(Long userId);
    List<Grievance> findByUser(User user);
    List<Grievance> findByUserId(Long userId);

    List<Grievance> findByStatus(Grievance.Status status);

    @Query("SELECT g FROM Grievance g WHERE g.status = :status " +
           "AND NOT EXISTS (SELECT a.id FROM OfficerAssignment a WHERE a.grievance = g)")
    List<Grievance> findUnassignedByStatus(@Param("status") Grievance.Status status);

    List<Grievance> findByCategoryCategoryId(Long categoryId);

    @Query("SELECT c.categoryName AS name, CAST(COUNT(g) AS double) AS value " +
            "FROM Grievance g JOIN g.category c GROUP BY c.categoryName")
    List<ChartData> findGrievancesByCategory();

    @Query("SELECT g.location AS name, CAST(COUNT(g) AS double) AS value " +
            "FROM Grievance g WHERE g.location IS NOT NULL GROUP BY g.location ORDER BY value DESC")
    List<ChartData> findGrievancesByLocation();

    @Query("SELECT c.categoryName AS name, AVG(TIMESTAMPDIFF(HOUR, g.createdAt, g.updatedAt)) AS value " +
            "FROM Grievance g JOIN g.category c " +
            "WHERE g.status = 'RESOLVED' " +
            "GROUP BY c.categoryName")
    List<ChartData> findAvgResolutionTimeByCategory();
}