package org.delcom.demoifs18005springbootcashflow.adapter.repository;

import org.delcom.demoifs18005springbootcashflow.domain.entity.SortOption;
import org.delcom.demoifs18005springbootcashflow.domain.entity.Transaction;
import org.delcom.demoifs18005springbootcashflow.domain.entity.TransactionType;
import org.delcom.demoifs18005springbootcashflow.domain.repository.ITransactionRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * In-memory {@link ITransactionRepository} adapter for fast unit testing.
 */
public class TransactionRepository extends InMemoryRepository<Transaction> implements ITransactionRepository {

    @Override
    protected int getId(Transaction entity) {
        return entity.getId();
    }

    @Override
    public synchronized Transaction create(
            int userId,
            String description,
            long amount,
            TransactionType type,
            String proofPath
    ) {
        Transaction tx = new Transaction(
                nextId(),
                userId,
                description,
                amount,
                type,
                proofPath,
                LocalDateTime.now()
        );
        return save(tx);
    }

    @Override
    public synchronized List<Transaction> findByUserId(int userId) {
        return findBy(tx -> tx.getUserId() == userId).stream()
                .sorted(SortOption.NEWEST_FIRST.comparator())
                .toList();
    }

    @Override
    public synchronized Transaction update(Transaction transaction) {
        return save(transaction);
    }
}
