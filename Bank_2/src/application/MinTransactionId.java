package application;

//import java.math.BigDecimal;
//import java.math.BigInteger;
import java.sql.ResultSet;
import java.sql.SQLException;

import database.Database;
import database.TransactionDao;

public class MinTransactionId implements Runnable {
	final private String sql = "SELECT MAX(transaction_id) FROM transactions";
	MinTransactionId() {}
	
	public void run() {
		System.out.println("THREAD START: SETTING MIN TRANSACTION ID");
		try(ResultSet results = Database.getConnection().createStatement().executeQuery(sql)) {
			if(results.next()) {
				TransactionDao.SetTransactionCount(results.getLong(1));
			}
		} catch (SQLException databaseError) {
			databaseError.printStackTrace();
		} System.out.println("THREAD EXITTING: SETTING MIN TRANSACTION ID");
	}
}
