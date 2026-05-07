package com.splitsettle.repository;

import com.splitsettle.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    // Spring generates: SELECT * FROM expenses WHERE group_id = ?
    List<Expense> findByGroupId(Long groupId);
}
