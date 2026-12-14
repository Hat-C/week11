package database;
//package application;

import java.sql.Connection;
import java.sql.DriverManager;
//import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Database {
	private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
	private static final String DB_URL = "jdbc:mysql://localhost:3306/bankassign2";
	private static final String DB_USER = "root";
	private static final String DB_PASSWORD = "class123"; // Change this
	
	
	public static Connection getConnection() throws SQLException {
		Connection connection = null;
		try {
			Class.forName(DB_DRIVER);
		} catch (ClassNotFoundException exception) {
			
		}
		try {
			connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
		} catch (SQLException exception) {
			throw new SQLException();
		}
		return connection;
	}
}

//PUT DAOS IN THIS PACKAGE TOO
