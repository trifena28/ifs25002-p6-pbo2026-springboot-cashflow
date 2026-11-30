package org.delcom.demoifs18005springbootcashflow.domain.repository;

import org.delcom.demoifs18005springbootcashflow.domain.entity.Transaction;
import org.delcom.demoifs18005springbootcashflow.domain.entity.TransactionType;

import java.util.List;

/**
 * Repository port for managing {@link Transaction} records.
 */
public interface ITransactionRepository extends IRepository<Transaction, Integer> {

    Transaction create(int userId, String description, long amount, TransactionType type, String proofPath);

    List<Transaction> findByUserId(int userId);

    Transaction update(Transaction transaction);
}
