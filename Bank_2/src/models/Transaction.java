package models;

import java.math.BigDecimal;
import java.util.ArrayList;

import database.TransactionDao;

public class Transaction {
	static Thread inProcessThread = null;
	private static ArrayList<TransactionDao> accountTransactions = new ArrayList<TransactionDao>();
	public static ArrayList<TransactionDao> getTransactionsList() {
		return accountTransactions;
	}
	
	public static void setTransactionsList(ArrayList<TransactionDao> input) {
		accountTransactions = input;
		System.out.println(accountTransactions);
	}

	public static void addTransactionToList(TransactionDao newTransaction) {
		int tempIndex = 0;
		if(!accountTransactions.isEmpty()) {
			while(newTransaction.GetPerformed().compareTo(accountTransactions.get(tempIndex).GetPerformed())<0) {
				tempIndex++;
			}
		}
		accountTransactions.add(tempIndex, newTransaction);
	}
	
	public static void addTransactionToList(int account_id, boolean transaction_is_deposit, BigDecimal amount, BigDecimal balanceAfter) {
		addTransactionToList(new TransactionDao(account_id,transaction_is_deposit,amount,balanceAfter));
	}

	public static void createTransaction(int account_id, boolean transaction_is_deposit, BigDecimal amount, BigDecimal balanceAfter) throws Exception {
		TransactionDao newTransaction;
		try {
			newTransaction = new TransactionDao(account_id,transaction_is_deposit,amount,balanceAfter);
			addTransactionToList(newTransaction);
		} catch (Exception err) {
			System.out.println("COULD NOT CREATE JAVA OBJECT");
			return;
		}
	}
	public static TransactionDao createTransactionObject(int account_id, boolean transaction_is_deposit, BigDecimal amount, BigDecimal balanceAfter) throws Exception {
		//TransactionDao newTransaction;
		try {
			return new TransactionDao(account_id,transaction_is_deposit,amount,balanceAfter);
		} catch (Exception err) {
			System.out.println("COULD NOT CREATE JAVA OBJECT");
			return null;
		}
	}
}
