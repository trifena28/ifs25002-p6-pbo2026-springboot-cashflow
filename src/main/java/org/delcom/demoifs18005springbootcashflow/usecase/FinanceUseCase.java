package org.delcom.demoifs18005springbootcashflow.usecase;

import org.delcom.demoifs18005springbootcashflow.domain.entity.SortOption;
import org.delcom.demoifs18005springbootcashflow.domain.entity.Transaction;
import org.delcom.demoifs18005springbootcashflow.domain.entity.TransactionType;
import org.delcom.demoifs18005springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.demoifs18005springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.demoifs18005springbootcashflow.domain.exception.ValidationException;
import org.delcom.demoifs18005springbootcashflow.domain.repository.ITransactionRepository;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Use cases for personal cashflow transactions, balance calculations, filtering, and sorting.
 */
public class FinanceUseCase {

    private final ITransactionRepository transactionRepository;

    public FinanceUseCase(ITransactionRepository transactionRepository) {
        this.transactionRepository = Objects.requireNonNull(
                transactionRepository,
                "transactionRepository tidak boleh null"
        );
    }

    /**
     * Adds a transaction using numeric amount input.
     *
     * @param userId      owner user ID
     * @param description transaction description
     * @param amount      positive transaction amount
     * @param type        transaction type
     * @param proofPath   optional uploaded proof path
     * @return persisted transaction
     * @throws ValidationException if validation fails
     */
    public Transaction addTransaction(
            int userId,
            String description,
            long amount,
            TransactionType type,
            String proofPath
    ) throws ValidationException {
        validateUserId(userId);
        String validDescription = validateDescription(description);
        validateAmount(amount);
        TransactionType validType = validateType(type);
        String normalizedProof = normalizeProofPath(proofPath);
        return transactionRepository.create(userId, validDescription, amount, validType, normalizedProof);
    }

    /**
     * Adds a transaction by parsing textual amount input.
     *
     * @param userId      owner user ID
     * @param description transaction description
     * @param amountText  amount text (digits/numeric string)
     * @param type        transaction type
     * @param proofPath   optional uploaded proof path
     * @return persisted transaction
     * @throws ValidationException if text is non-numeric or validation fails
     */
    public Transaction addTransaction(
            int userId,
            String description,
            String amountText,
            TransactionType type,
            String proofPath
    ) throws ValidationException {
        long parsedAmount = parseAmountText(amountText);
        return addTransaction(userId, description, parsedAmount, type, proofPath);
    }

    /**
     * Updates an existing transaction owned by {@code userId}.
     *
     * @param userId        owner user ID
     * @param transactionId transaction ID
     * @param description   updated description
     * @param amount        updated amount
     * @param type          updated type
     * @param proofPath     optional updated proof path
     * @return updated transaction
     * @throws ValidationException     if input or ownership check fails
     * @throws EntityNotFoundException if transaction does not exist
     */
    public Transaction updateTransaction(
            int userId,
            int transactionId,
            String description,
            long amount,
            TransactionType type,
            String proofPath
    ) throws ValidationException, EntityNotFoundException {
        Transaction existing = requireOwnedTransaction(userId, transactionId);
        existing.setDescription(validateDescription(description));
        validateAmount(amount);
        existing.setAmount(amount);
        existing.setType(validateType(type));
        if (proofPath != null) {
            existing.setProofPath(normalizeProofPath(proofPath));
        }
        return transactionRepository.update(existing);
    }

    /**
     * Deletes a transaction owned by {@code userId}.
     *
     * @param userId        owner user ID
     * @param transactionId transaction ID
     * @throws ValidationException     if ID invalid or user does not own the record
     * @throws EntityNotFoundException if transaction does not exist
     */
    public void deleteTransaction(int userId, int transactionId)
            throws ValidationException, EntityNotFoundException {
        requireOwnedTransaction(userId, transactionId);
        transactionRepository.deleteById(transactionId);
    }

    /**
     * Retrieves a single transaction owned by {@code userId}.
     *
     * @param userId        owner user ID
     * @param transactionId transaction ID
     * @return matching transaction
     * @throws ValidationException     if ID invalid or ownership check fails
     * @throws EntityNotFoundException if transaction does not exist
     */
    public Transaction getTransaction(int userId, int transactionId)
            throws ValidationException, EntityNotFoundException {
        return requireOwnedTransaction(userId, transactionId);
    }

    /**
     * Lists transactions for {@code userId} filtered by keyword and type and ordered by {@code sortOption}.
     * Defaults to {@link SortOption#NEWEST_FIRST} and {@link TransactionTypeFilter#ALL}.
     *
     * @param userId     owner user ID
     * @param keyword    optional case-insensitive description substring filter
     * @param typeFilter optional transaction type filter
     * @param sortOption optional sort option (defaults to {@link SortOption#NEWEST_FIRST})
     * @return filtered and sorted list of transactions
     * @throws ValidationException if {@code userId <= 0}
     */
    public List<Transaction> listTransactions(
            int userId,
            String keyword,
            TransactionTypeFilter typeFilter,
            SortOption sortOption
    ) throws ValidationException {
        validateUserId(userId);
        String normalizedKeyword = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        TransactionTypeFilter effectiveFilter = typeFilter == null ? TransactionTypeFilter.ALL : typeFilter;
        SortOption effectiveSort = sortOption == null ? SortOption.NEWEST_FIRST : sortOption;

        return transactionRepository.findByUserId(userId).stream()
                .filter(effectiveFilter::matches)
                .filter(tx -> normalizedKeyword.isEmpty()
                        || tx.getDescription().toLowerCase(Locale.ROOT).contains(normalizedKeyword))
                .sorted(effectiveSort.comparator())
                .toList();
    }

    /**
     * Lists transactions for {@code userId} using default newest-first ordering.
     *
     * @param userId owner user ID
     * @return transactions ordered newest first
     * @throws ValidationException if {@code userId <= 0}
     */
    public List<Transaction> listTransactions(int userId) throws ValidationException {
        return listTransactions(userId, null, TransactionTypeFilter.ALL, SortOption.NEWEST_FIRST);
    }

    /**
     * Calculates total income for {@code userId}.
     *
     * @param userId owner user ID
     * @return sum of income amounts
     * @throws ValidationException if {@code userId <= 0}
     */
    public long getTotalIncome(int userId) throws ValidationException {
        validateUserId(userId);
        return transactionRepository.findByUserId(userId).stream()
                .filter(tx -> tx.getType() == TransactionType.INCOME)
                .mapToLong(Transaction::getAmount)
                .sum();
    }

    /**
     * Calculates total expenses for {@code userId}.
     *
     * @param userId owner user ID
     * @return sum of expense amounts
     * @throws ValidationException if {@code userId <= 0}
     */
    public long getTotalExpense(int userId) throws ValidationException {
        validateUserId(userId);
        return transactionRepository.findByUserId(userId).stream()
                .filter(tx -> tx.getType() == TransactionType.EXPENSE)
                .mapToLong(Transaction::getAmount)
                .sum();
    }

    /**
     * Calculates net cashflow balance ({@code totalIncome - totalExpense}) for {@code userId}.
     *
     * @param userId owner user ID
     * @return net balance
     * @throws ValidationException if {@code userId <= 0}
     */
    public long getBalance(int userId) throws ValidationException {
        validateUserId(userId);
        return transactionRepository.findByUserId(userId).stream()
                .mapToLong(Transaction::signedAmount)
                .sum();
    }

    /**
     * Counts all transactions belonging to {@code userId}.
     *
     * @param userId owner user ID
     * @return number of transactions
     * @throws ValidationException if {@code userId <= 0}
     */
    public int countTransactions(int userId) throws ValidationException {
        validateUserId(userId);
        return transactionRepository.findByUserId(userId).size();
    }

    /**
     * Parses textual numeric amount input.
     *
     * @param amountText numeric string
     * @return parsed long amount
     * @throws ValidationException if input is null, blank, non-numeric, or non-positive
     */
    public static long parseAmountText(String amountText) throws ValidationException {
        String trimmed = amountText == null ? "" : amountText.trim();
        if (trimmed.isEmpty()) {
            throw new ValidationException("Jumlah transaksi wajib diisi.");
        }
        try {
            long parsed = Long.parseLong(trimmed);
            validateAmount(parsed);
            return parsed;
        } catch (NumberFormatException ex) {
            throw new ValidationException("Jumlah transaksi harus berupa angka bulat yang valid.");
        }
    }

    private Transaction requireOwnedTransaction(int userId, int transactionId)
            throws ValidationException, EntityNotFoundException {
        validateUserId(userId);
        if (transactionId <= 0) {
            throw new ValidationException("ID transaksi tidak valid.");
        }
        Transaction tx = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Transaksi dengan ID " + transactionId + " tidak ditemukan."
                ));
        if (tx.getUserId() != userId) {
            throw new ValidationException("Anda tidak memiliki akses ke transaksi ini.");
        }
        return tx;
    }

    private static void validateUserId(int userId) throws ValidationException {
        if (userId <= 0) {
            throw new ValidationException("ID pengguna tidak valid.");
        }
    }

    private static String validateDescription(String description) throws ValidationException {
        String trimmed = description == null ? "" : description.trim();
        if (trimmed.isEmpty()) {
            throw new ValidationException("Keterangan transaksi wajib diisi.");
        }
        return trimmed;
    }

    private static void validateAmount(long amount) throws ValidationException {
        if (amount <= 0) {
            throw new ValidationException("Jumlah transaksi harus lebih dari 0.");
        }
    }

    private static TransactionType validateType(TransactionType type) throws ValidationException {
        if (type == null) {
            throw new ValidationException("Tipe transaksi wajib dipilih.");
        }
        return type;
    }

    private static String normalizeProofPath(String proofPath) {
        if (proofPath == null || proofPath.isBlank()) {
            return null;
        }
        return proofPath.trim();
    }
}
