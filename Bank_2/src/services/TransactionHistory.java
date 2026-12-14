package services;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

//import application.Main;
import database.Database;
import database.TransactionDao;
import models.Account;

public class TransactionHistory implements Runnable {
	int account_id;
	TransactionHistory() {
		this.account_id = Account.GetLoggedInAccountId();
	}
	TransactionHistory(int account_id) {
		this.account_id = account_id;
	}
	
	public void run() {
		System.out.println("THREAD START: TRANSACTION HISTORY: id="+account_id);
		String sqlQuery = "SELECT * FROM transactions WHERE account_id="+account_id+" ORDER BY transaction_time DESC, transaction_id DESC";
		try(ResultSet results = Database.getConnection().createStatement().executeQuery(sqlQuery)) {
			ArrayList<TransactionDao> transactionsList = new ArrayList<TransactionDao>();
			while(results.next()) {
				/*
				System.out.println(results.getLong("transaction_id"));
				System.out.println(results.getInt("account_id"));
				System.out.println(results.getBoolean("transaction_is_deposit"));
				System.out.println(results.getBigDecimal("amount"));
				System.out.println(results.getBigDecimal("balance_after"));
				System.out.println(results.getDate("transaction_time"));*/
				transactionsList.add(new TransactionDao(results.getLong("transaction_id"), account_id, results.getBoolean("transaction_is_deposit"), results.getBigDecimal("amount"), results.getBigDecimal("balance_after"), results.getDate("transaction_time")));
			}
			//Transaction.setTransactionsList(transactionsList);
			AtmService.SetTransactionHistory(transactionsList);
		} catch (SQLException databaseError) {
			databaseError.printStackTrace();
			AtmService.SetTransactionHistory();
		}
		
		System.out.println("THREAD EXITTING: TRANSACTION DATABASE RETRIEVE");
	}
}