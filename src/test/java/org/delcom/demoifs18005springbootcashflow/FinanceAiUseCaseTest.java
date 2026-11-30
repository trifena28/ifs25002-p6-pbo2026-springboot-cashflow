package org.delcom.demoifs18005springbootcashflow;

import org.delcom.demoifs18005springbootcashflow.adapter.ai.InMemoryFinanceAiService;
import org.delcom.demoifs18005springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.demoifs18005springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.demoifs18005springbootcashflow.domain.entity.Transaction;
import org.delcom.demoifs18005springbootcashflow.domain.exception.ValidationException;
import org.delcom.demoifs18005springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.demoifs18005springbootcashflow.usecase.FinanceUseCase;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FinanceAiUseCaseTest {

    @Test
    void generatesAndSavesTransactions() throws Exception {
        FinanceUseCase financeUseCase = new FinanceUseCase(new TransactionRepository());
        FinanceAiUseCase aiUseCase = new FinanceAiUseCase(new InMemoryFinanceAiService(), financeUseCase);

        assertThrows(ValidationException.class, () -> aiUseCase.generateTransactions(null));
        assertThrows(ValidationException.class, () -> aiUseCase.generateTransactions("   "));

        List<AiGeneratedTransaction> generated = aiUseCase.generateTransactions("Terima gaji bulanan");
        assertEquals(2, generated.size());

        List<Transaction> saved = aiUseCase.saveGeneratedTransactions(1, generated);
        assertEquals(2, saved.size());
        assertEquals(4_750_000L, financeUseCase.getBalance(1));

        assertThrows(ValidationException.class, () -> aiUseCase.saveGeneratedTransactions(1, null));
        assertThrows(ValidationException.class, () -> aiUseCase.saveGeneratedTransactions(1, List.of()));
        assertThrows(ValidationException.class,
                () -> aiUseCase.saveGeneratedTransactions(1, Arrays.asList((AiGeneratedTransaction) null)));
    }
}
