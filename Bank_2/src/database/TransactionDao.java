package database;

import java.util.Date;
import java.math.BigDecimal;

public class TransactionDao {
	static long transactionCount;
	final private long transaction_id;
	final private int account_id;
	final private boolean transaction_is_deposit;
	final private BigDecimal amount, balanceAfter;
	final private Date performed;
	public TransactionDao(int account_id, boolean is_deposit, BigDecimal amount, BigDecimal balanceAfter) {
		this.transaction_id = ++transactionCount;
		System.out.println("FJWRNOJIFLKS");
		this.account_id = account_id;
		this.transaction_is_deposit = is_deposit;
		this.amount = amount;
		this.balanceAfter = balanceAfter;
		this.performed = new Date();
	}
	public TransactionDao(long transaction_id, int account_id, boolean is_deposit, BigDecimal amount, BigDecimal balanceAfter, Date performed) {
		this.transaction_id = transaction_id;
		this.account_id = account_id;
		this.transaction_is_deposit = is_deposit;
		this.amount = amount;
		this.balanceAfter = balanceAfter;
		this.performed = performed;
	}

	public static void SetTransactionCount(long lastIndex) {
		transactionCount = lastIndex;
		//System.out.println("transaction count now: "+lastIndex);
	}

	public long GetTransactionId() {
		return this.transaction_id;
	}
	public int GetAccountId() {
		return this.account_id;
	}
	public boolean GetIsDeposit() {
		return this.transaction_is_deposit;
	}
	public BigDecimal GetAmount() {
		return this.amount;
	}
	public BigDecimal GetBalanceAfter() {
		return this.balanceAfter;
	}
	public Date GetPerformed() {
		return this.performed;
	}
}

