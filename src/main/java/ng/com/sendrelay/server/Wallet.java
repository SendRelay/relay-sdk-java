package ng.com.sendrelay.server;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * The account's wallet: the one balance live tasks are paid from (test tasks are free), and its
 * history. Amounts are in kobo. Works for a live key before the business is verified.
 */
public final class Wallet {
    private final Relay relay;

    Wallet(Relay relay) {
        this.relay = relay;
    }

    /** The balance. */
    public Balance get() {
        return relay.get("/sdk/wallet", null, Balance.class);
    }

    /**
     * Opens a SendRelay checkout to top the wallet up by card, bank transfer or USSD. Send the person
     * to {@code checkoutUrl}; they come back to {@code returnUrl}. For a connected app's key with
     * {@code wallet:topup}, made by the owner or an admin. Pass an {@code idempotencyKey} (may be
     * null) so a retry returns the same top-up.
     */
    public Topup createTopup(CreateTopupRequest request, String idempotencyKey) {
        return relay.post("/sdk/wallet/topups", request, idempotencyKey, Topup.class);
    }

    /** A top-up, checked with the payment provider first while it's unsettled. */
    public Topup getTopup(String topupId) {
        return relay.get("/sdk/wallet/topups/" + Relay.pathId("topupId", topupId), null, Topup.class);
    }

    /** One page of wallet history, newest first by default. {@code params} may be null. */
    public TransactionList listTransactions(ListParams params) {
        return relay.get("/sdk/wallet/transactions", params == null ? null : params.toQuery(), TransactionList.class);
    }

    /** Every matching transaction, fetched page by page as you iterate. */
    public Iterable<Transaction> listAllTransactions(ListParams params) {
        ListParams first = params == null ? new ListParams(null, null, null, null, null) : params;
        return () -> new Iterator<>() {
            private Iterator<Transaction> page = List.<Transaction>of().iterator();
            private String cursor = first.cursor();
            private boolean more = true;

            @Override
            public boolean hasNext() {
                while (!page.hasNext() && more) {
                    TransactionList response =
                            listTransactions(new ListParams(first.limit(), first.order(), cursor, first.type(), first.taskId()));
                    page = response.data().iterator();
                    cursor = response.cursor();
                    more = response.hasMore() && cursor != null && !cursor.isEmpty();
                }
                return page.hasNext();
            }

            @Override
            public Transaction next() {
                if (!hasNext()) throw new NoSuchElementException();
                return page.next();
            }
        };
    }

    /**
     * Filters for {@link #listTransactions}. Any may be null. {@code order} is "asc" or "desc" (default);
     * {@code type} keeps one kind, such as TASK_DEBIT; {@code taskId} keeps one task's debits and refunds.
     */
    public record ListParams(Integer limit, String order, String cursor, String type, String taskId) {
        Map<String, Object> toQuery() {
            Map<String, Object> query = new LinkedHashMap<>();
            query.put("limit", limit);
            query.put("order", order);
            query.put("cursor", cursor);
            query.put("type", type);
            query.put("taskId", taskId);
            return query;
        }
    }

    /** {@code amount} in kobo, from 500000 (₦5,000); {@code returnUrl} on your app's registered address. */
    public record CreateTopupRequest(long amount, String returnUrl) {}

    /**
     * A wallet top-up. {@code status} is PENDING, COMPLETED or FAILED; {@code method} (CARD,
     * BANK_TRANSFER or USSD) is set once completed; {@code checkoutUrl} is null once settled or
     * expired; {@code balance} is the wallet balance now. Amounts in kobo.
     */
    public record Topup(
            String id,
            String status,
            long amount,
            String currency,
            String method,
            String checkoutUrl,
            String expiresAt,
            String createdAt,
            long balance) {}

    public record LowBalanceAlert(boolean enabled, long threshold) {}

    /** A bank account that tops the wallet up by transfer. */
    public record FundingAccount(String bank, String number, String name) {}

    /** {@code fundingAccount} is null until one is issued. */
    public record Balance(long balance, String currency, LowBalanceAlert lowBalanceAlert, FundingAccount fundingAccount) {}

    /**
     * One movement on the wallet; {@code amount} is negative for money out. {@code type} is WALLET_TOPUP,
     * LAUNCH_CREDIT, INSURANCE_PAYOUT, PAYOUT, REFUND, TASK_DEBIT, TASK_EARNINGS, DISPUTE_REFUND,
     * PRE_AUTH_HOLD, PRE_AUTH_CAPTURE or PRE_AUTH_VOID; {@code status} is COMPLETED, PENDING, RELEASED,
     * DISPUTED, REFUNDED, SPLIT or FAILED.
     */
    public record Transaction(
            String id,
            String userId,
            String userType,
            String reference,
            String method,
            String type,
            String status,
            long amount,
            String description,
            Long balanceAfter,
            String taskId,
            String receiptUrl,
            String releaseAt,
            String releasedAt,
            String disputedAt,
            String disputeId,
            String createdAt,
            String updatedAt) {}

    public record TransactionList(List<Transaction> data, boolean hasMore, String cursor) {}
}
