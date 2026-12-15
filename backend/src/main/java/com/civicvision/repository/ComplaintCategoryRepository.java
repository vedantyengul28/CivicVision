// backend/src/main/java/com/CivicVision/repository/ComplaintCategoryRepository.java
package com.civicvision.repository;

import com.civicvision.model.ComplaintCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintCategoryRepository extends JpaRepository<ComplaintCategory, Long> {
    List<ComplaintCategory> findAllByOrderByCategoryNameAsc();
    boolean existsByCategoryName(String categoryName);
}