package services;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import database.Database;
import database.TransactionDao;
import models.Transaction;

public class InsertTransationIntoDatabase implements Runnable {
	final private String createSQL = "INSERT INTO transactions "
	        + "(transaction_id, account_id, transaction_is_deposit, amount, balance_after, transaction_time)"
	        + "VALUES (?, ?, ?, ?, ?, ?)";
	final int accountId;
	final boolean isDeposit;
	final BigDecimal amount, balanceAfter;
	InsertTransationIntoDatabase(int accountId, boolean isDeposit, BigDecimal amount, BigDecimal balanceAfter) {
		this.accountId = accountId;
		this.isDeposit = isDeposit;
		this.amount = amount;
		this.balanceAfter = balanceAfter;
	}
	
	public void run() {
		try(PreparedStatement statement = Database.getConnection().prepareStatement(createSQL)) {
			TransactionDao newTransaction = Transaction.createTransactionObject(accountId, isDeposit, amount, balanceAfter);
			statement.setObject(1, newTransaction.GetTransactionId());
		    statement.setInt(2, newTransaction.GetAccountId());
		    statement.setBoolean(3, newTransaction.GetIsDeposit());
		    statement.setBigDecimal(4, newTransaction.GetAmount());
		    statement.setBigDecimal(5, newTransaction.GetBalanceAfter());
		    statement.setDate(6, new java.sql.Date(newTransaction.GetPerformed().getTime()));
		    if (statement.executeUpdate()!= 1) { throw new SQLException(); }
		} catch (SQLException e) {
			System.out.println("FAILED TO ADD TRANSACTION TO DATABASE");
			e.printStackTrace();
		} catch (Exception e) {
			System.out.println("FAILED TO CREATE TRANSACTION");
			e.printStackTrace();
		} System.out.println("END THREAD: DATABASE: INSERT TRANSACTION");
	}
}
