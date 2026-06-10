package com.expensetracker.repository;

import com.expensetracker.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUserIdOrderByDateDesc(Long userId);

    Optional<Expense> findByIdAndUserId(Long id, Long userId);

    // Returns category -> total amount map for the given user
    @Query("SELECT e.category AS category, SUM(e.amount) AS total " +
           "FROM Expense e WHERE e.user.id = :userId GROUP BY e.category")
    List<Map<String, Object>> sumByCategory(@Param("userId") Long userId);
}
