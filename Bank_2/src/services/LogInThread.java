package services;

import java.sql.ResultSet;
import java.sql.SQLException;

import controller.LoginController;
import database.Database;
import models.Account;

public class LogInThread implements Runnable {
	//private Thread t;
	//private String threadName;
	private String account_num, pin;
	LogInThread(String account_num, String pin) {
		//threadName = "log in";
		this.account_num = account_num;
		this.pin = pin;
	}
	public void run() {
		System.out.println("THREAD START");
		String sqlQuery = "SELECT * FROM accounts WHERE account_num='"+account_num+"'";
		try (ResultSet results = Database.getConnection().createStatement().executeQuery(sqlQuery); ) {
			System.out.println(results);
			if(results.next()) {
				LoginController.logIn(Account.getAccountObject(results.getInt("account_id"), account_num, results.getString("customer_name"), results.getString("pin_hash"), results.getBigDecimal("balance"), results.getDate("created_at")),pin);
			} else {
				System.out.println("404: account_number "+account_num+" not found");
				throw new Exception();
			}
		} catch (SQLException ex) {
			ex.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		} System.out.println("END THREAD: LOGIN");
	} 
}
