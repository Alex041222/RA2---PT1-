package es.ilerna.M0486.ra2.p1.main;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnector {
	private static Connection connection = null;
	private static final String DB_URL = "jdbc:mysql://localhost/ra2-p1-db";
	
	private static final String USER = "root";
	private static final String PASSW = "1234";
	
		
	public Connection connector() throws Exception {
		connection = DriverManager.getConnection(DB_URL + "?user=" + USER + " &password=" + PASSW);
		
		return connection;
	}
	
	public static void closeConnection() {
		try {
			if (connection != null)
				connection.close();		// Tanquem la connexió
		} catch (SQLException se) {
			se.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
