package org.delcom.demoifs18005springbootcashflow.usecase;

import org.delcom.demoifs18005springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.demoifs18005springbootcashflow.domain.entity.Transaction;
import org.delcom.demoifs18005springbootcashflow.domain.exception.DomainException;
import org.delcom.demoifs18005springbootcashflow.domain.exception.ValidationException;
import org.delcom.demoifs18005springbootcashflow.domain.repository.IFinanceAiService;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Use cases for generating cashflow transactions using AI and persisting approved suggestions.
 */
public class FinanceAiUseCase {

    private final IFinanceAiService financeAiService;
    private final FinanceUseCase financeUseCase;

    public FinanceAiUseCase(IFinanceAiService financeAiService, FinanceUseCase financeUseCase) {
        this.financeAiService = Objects.requireNonNull(financeAiService, "financeAiService tidak boleh null");
        this.financeUseCase = Objects.requireNonNull(financeUseCase, "financeUseCase tidak boleh null");
    }

    /**
     * Generates transaction suggestions from a natural-language prompt.
     *
     * @param prompt user financial prompt
     * @return generated transaction items
     * @throws DomainException if prompt is blank or AI generation fails
     */
    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        String trimmed = prompt == null ? "" : prompt.trim();
        if (trimmed.isEmpty()) {
            throw new ValidationException("Prompt catatan keuangan wajib diisi.");
        }
        return financeAiService.generateTransactions(trimmed);
    }

    /**
     * Saves all generated AI transactions into persistent storage for the specified user.
     *
     * @param userId owner user ID
     * @param items  generated transaction items to save
     * @return persisted transactions
     * @throws ValidationException if list is empty or any item fails validation
     */
    public List<Transaction> saveGeneratedTransactions(int userId, List<AiGeneratedTransaction> items)
            throws ValidationException {
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Tidak ada transaksi hasil AI untuk disimpan.");
        }
        List<Transaction> saved = new ArrayList<>(items.size());
        for (AiGeneratedTransaction item : items) {
            if (item == null) {
                throw new ValidationException("Item transaksi AI tidak boleh null.");
            }
            saved.add(financeUseCase.addTransaction(
                    userId,
                    item.description(),
                    item.amount(),
                    item.type(),
                    null
            ));
        }
        return saved;
    }
}
