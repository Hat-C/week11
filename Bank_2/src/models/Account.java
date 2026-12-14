package models;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import database.Database;
import main.InsufficientFundsException;
import main.TransactionDenied;
import database.AccountDao;

public class Account {
	static private AccountDao currentAccount = null;
	public static AccountDao GetLoggedInAccount() { return currentAccount; }
	public static void SetLoggedInAccount(AccountDao newAccount) { currentAccount = newAccount; }
	public static Integer GetLoggedInAccountId() {
		if(currentAccount==null) { return null;
		} else { return currentAccount.GetId(); }
	}
	public static String GetLoggedInAccountNumber() {
		if(currentAccount==null) { return null;
		} else { return currentAccount.GetAccountNumber(); }
	}
	public static BigDecimal GetLoggedInAccountBalance() {
		if(currentAccount==null) { return null;
		} else { return currentAccount.GetBalance(); }
	}
	static Thread inProcessThread = null;

	public static void createAccount(String account_num, String customer_name, String pin, BigDecimal balance) throws Exception {
		AccountDao newUser;
		try {
			newUser = new AccountDao(account_num,customer_name,pin,balance);
		} catch (Exception err) {
			System.out.println("COULD NOT CREATE JAVA OBJECT");
			return;
		}
		String sql = "INSERT INTO accounts "
				+ "(account_id, account_num, customer_name, pin_hash, balance, created_at)"
				+ "VALUES (?, ?, ?, ?, ?, ?)";
		try (PreparedStatement statement = Database.getConnection().prepareStatement(sql)){
			statement.setInt(1, newUser.GetId());
	    	statement.setString(2, account_num);
	    	statement.setString(3, customer_name);
	    	statement.setString(4, newUser.GetPinHash());
	    	statement.setBigDecimal(5, balance);
	    	statement.setDate(6, new java.sql.Date(newUser.GetCreatedOn().getTime()));// Date.valueOf());
	    	if(statement.executeUpdate()!=1) {
	    		throw new SQLException();
	    	}
		} catch (SQLException errorSQL) {
			System.out.println("DATABASE ERROR: ACCOUNT: CREATE");
			errorSQL.printStackTrace();
			throw new SQLException();
		} catch (Exception error404) {
			System.out.println(":(");
			error404.printStackTrace();
			throw new Exception();
		}
	}

	public static AccountDao createAccountObject(String account_num, String customer_name, String pin, BigDecimal balance) {
		try {
			return new AccountDao(account_num,customer_name,pin,balance);
		} catch (Exception err) {
			System.out.println("COULD NOT CREATE JAVA OBJECT");
			return null;
		}		
	}
	public static AccountDao getAccountObject(int account_id, String account_num, String customer_name, String pin, BigDecimal balance, Date created_on) {
		try {
			return new AccountDao(account_id, account_num,customer_name,pin,balance,created_on);
		} catch (Exception err) {
			System.out.println("COULD NOT CREATE JAVA OBJECT");
			return null;
		}
	}

	public static BigDecimal changeBalance(boolean isDeposit, BigDecimal amount) throws Exception {
		if(currentAccount==null) {
			System.out.println("no account logged in");
			throw new Exception();
		} else if(amount.compareTo(BigDecimal.ZERO)!=1) {
			System.out.println("ACCOUNT: "+(isDeposit?"DEPOSIT":"WITHDRAW")+": INPUT MUST BE A REAL NUMBER");
			throw new TransactionDenied();
		}
		try {
			if(isDeposit) { currentAccount.Deposit(amount);
			} else { currentAccount.Withdraw(amount); }
			return currentAccount.GetBalance();
		} catch(InsufficientFundsException err) {
			System.out.println("Insufficent funds :(");
			throw new InsufficientFundsException();
		}
	}
}