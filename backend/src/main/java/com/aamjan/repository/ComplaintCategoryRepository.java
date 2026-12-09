// backend/src/main/java/com/aamjan/repository/ComplaintCategoryRepository.java
package com.aamjan.repository;

import com.aamjan.model.ComplaintCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintCategoryRepository extends JpaRepository<ComplaintCategory, Long> {
    List<ComplaintCategory> findAllByOrderByCategoryNameAsc();
}