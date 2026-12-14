package services;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;

import application.Main;
import controller.LoginController;
import database.TransactionDao;
import main.InsufficientFundsException;
import main.TransactionDenied;
import models.Account;
import models.Transaction;

public class AtmService{
	static int currentAccountId;
	static int activeTransactionCalls = 0;

	
	public static void setCurrentAccountId(int accountId) { //called once logged in
		currentAccountId = accountId;
		Main.switchScene("exchange");
	}
	
	public static void attemptTransaction(boolean isDeposit, BigDecimal amount) throws Exception {
		activeTransactionCalls++;
		try {
			BigDecimal newBalance = Account.changeBalance(isDeposit, amount);
			System.out.println("NEW BALANCE MADE");
			if(activeTransactionCalls==1) {
				System.out.println("RUN UPDATE DATABASE BALANCE");
				Thread updateBalance = new Thread(new UpdateBalanceAccountDatabase(currentAccountId,newBalance));
				updateBalance.start();
			}
			System.out.println("RUN INSERT DATABASE TRANSACTION");
			Thread insertHistory = new Thread(new InsertTransationIntoDatabase(currentAccountId,true,amount,newBalance));
			insertHistory.start();
		} catch (TransactionDenied transactionDenied) {
			//System.out.println("EXCHANGE FAILED: INCORRECT AMOUTN");
			Main.AlertPopUp("transaction must have a real amount");
		}  catch (InsufficientFundsException insufficentFunds) {
			//System.out.println("EXCHANGE FAILED: INSUFFICENT FUNDS");
			Main.AlertPopUp("INSUFFICENT FUNDS: cannot withdraw $"+amount);
		} catch (SQLException sqlError) {
			Main.AlertPopUp("error with server");
			//System.out.println("EXCHANGE FAILED: SQL ERROR");
		} catch (Exception neutralError) {
			System.out.println("EXCHANGE FAILED: UNKNOWN ERROR");
		} finally {
			activeTransactionCalls--;
		}
	}

	public static ArrayList<TransactionDao> getTransactions() {
		return Transaction.getTransactionsList();
	}
	
	public static void RefreshTransactionHistory() {
		System.out.println("ATM: START HISTORY REFRESH");
		Main.setHistoryContext("grabbing transactions");
		Thread getHistory = new Thread(new TransactionHistory(currentAccountId));
		getHistory.start();
	}
	public static void SetTransactionHistory(ArrayList<TransactionDao> transactionsList) {
		System.out.println("awa");
		Transaction.setTransactionsList(transactionsList);
		Main.setHistoryContext("history available");
	}
	public static void SetTransactionHistory() {
		System.out.println("owo");
		Main.setHistoryContext("failed to retrieve");
	}
	
	public static void LogIn(String accountNum, String pin) {
		try {
			if(accountNum.length()==0||pin.length()==0) {return;}
			System.out.print("ATM: LOGIN");
			Thread LogIn = new Thread(new LogInThread(accountNum,pin));
			LogIn.start();
		} catch (Exception e) { //Interrupted
			// TODO Auto-generated catch block
			e.printStackTrace();
			return;
		}
	}
	
	public static boolean LogOut() {
		if(activeTransactionCalls>0) {
			return false;
		} else {
			LoginController.logOut();
			return true;
		}
	}
	
}







