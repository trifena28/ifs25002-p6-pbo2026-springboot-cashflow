package org.delcom.demoifs18005springbootcashflow.domain.repository;

import org.delcom.demoifs18005springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.demoifs18005springbootcashflow.domain.exception.DomainException;

import java.util.List;

/**
 * AI service port for extracting structured cashflow transactions from free-text prompts.
 */
public interface IFinanceAiService {

    /**
     * Generates transaction suggestions from a natural-language financial prompt.
     *
     * @param prompt user description of income or expenses
     * @return list of parsed transactions
     * @throws DomainException if generation or parsing fails
     */
    List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException;
}
