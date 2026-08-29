package com.translink.api.repository;

import com.translink.api.model.ExpenseReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseReceiptRepository extends JpaRepository<ExpenseReceipt, String> {
    List<ExpenseReceipt> findByExpenseId(String expenseId);
}
