package uni.db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
	// JDBC driver class for MySQL
	private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
	// Database URL (database name: museum)
	private static final String URL = "jdbc:mysql://localhost/uniconsult";
	// Database username
	private static final String USER = "root";
	// Database password
	private static final String PASSWORD = "";

	public static Connection getConnection() {
		Connection conn = null;
		try {
			// 1. Load MySQL JDBC driver
			Class.forName(DRIVER);

			// 2. Establish connection
			conn = DriverManager.getConnection(URL, USER, PASSWORD);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return conn;
	}
}