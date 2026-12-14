package services;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import database.Database;

public class UpdateBalanceAccountDatabase implements Runnable {
	final private String updateSQL = "UPDATE accounts SET balance=? WHERE account_id=?";
	final int accountId;
	final BigDecimal newBalance;
	UpdateBalanceAccountDatabase(int accountId, BigDecimal newBalance) {
		this.accountId = accountId;
		this.newBalance = newBalance;
	}
	public void run() {
		try(PreparedStatement statement = Database.getConnection().prepareStatement(updateSQL)) {
		    statement.setBigDecimal(1, newBalance);
		    statement.setInt(2, accountId);
		    if (statement.executeUpdate()!= 1) { throw new SQLException(); }
		} catch (SQLException e) {
			System.out.println("FAILED TO UPDATE BALANCE IN DATABASE");
			e.printStackTrace();
		} System.out.println("END THREAD: DATABASE: UPDATE ACCOUNT BALANCE");
	}
}
