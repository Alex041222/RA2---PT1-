package es.ilerna.M0486.ra2.p1.main;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Main {

	private final static DBConnector connector = new DBConnector();
	private final static Scanner sc = new Scanner(System.in);
	
	public static void main(String[] args) throws Exception {
		
		int option;

		do {
			System.out.println("\n===== MENÚ =====");
			System.out.println("1. Crear taula 'student'");
			System.out.println("2. Afegir columna 'email' a la taula 'student'");
			System.out.println("3. Eliminar columna 'email' de la taula 'student'");
			System.out.println("4. Eliminar taula 'student'");
			System.out.println("0. Sortir");
			System.out.print("Selecciona una opció: ");
			
			while (!sc.hasNextInt()) {
				System.out.print("Introdueix un número vàlid: ");
				sc.next();
			}
			
			option = sc.nextInt();
			
			switch (option) {
				case 1:
					createTable();
					break;
				case 2:
					addEmailColumn();
					break;
				case 3:
					dropEmailColumn();
					break;
				case 4:
					dropTable();
					break;
				case 0:
					DBConnector.closeConnection();
					System.out.println("Sortint del programa...");
					break;
				default:
					System.out.println("Opció no vàlida.");
			}
		
		} while (option != 0);
		
		sc.close();
	}

	public static void createTable() {
		String sql = "CREATE TABLE IF NOT EXISTS student (" +
				"id INT PRIMARY KEY AUTO_INCREMENT, " +
				"name VARCHAR(50), " +
				"surname VARCHAR(50))";
	
		try (Connection conn = connector.connector();  
		     Statement stmt = conn.createStatement()) {
		    stmt.executeUpdate(sql);
		    System.out.println("Taula 'student' creada correctament.");
		} catch (SQLException e) {
		    System.out.println("Error en crear la taula: " + e.getMessage());
		} catch (Exception e) {
		    System.out.println("Error general: " + e.getMessage());
		}
	}
	
	public static void addEmailColumn() {
		String sql = "ALTER TABLE student ADD COLUMN email VARCHAR(100)";
		
			try (Connection conn = connector.connector();
			     Statement stmt = conn.createStatement()) {
			    stmt.executeUpdate(sql);
			    System.out.println("Columna 'email' afegida correctament a la taula 'student'.");
			} catch (SQLException e) {
			    System.out.println("Error en afegir la columna: " + e.getMessage());
			} catch (Exception e) {
			    System.out.println("Error general: " + e.getMessage());
			}
	}
	
	public static void dropEmailColumn() {
		String sql = "ALTER TABLE student DROP COLUMN email";
		
			try (Connection conn = connector.connector(); 
			     Statement stmt = conn.createStatement()) {
			    stmt.executeUpdate(sql);
			    System.out.println("Columna 'email' eliminada correctament de la taula 'student'.");
			} catch (SQLException e) {
			    if (e.getErrorCode() == 1091 || e.getMessage().toLowerCase().contains("column doesn't exist")) {
			        System.out.println("La columna 'email' no existeix i no es pot eliminar.");
			    } else {
			        System.out.println("Error en eliminar la columna: " + e.getMessage());
			    }
			} catch (Exception e) {
			    System.out.println("Error general: " + e.getMessage());
			}
	}
	
	public static void dropTable() {
				System.out.print("Introdueix el nom de la taula a eliminar: ");
				String tableName = sc.next();
				
				String sql = "DROP TABLE " + tableName;
				
				try (Connection conn = connector.connector();  
				     Statement stmt = conn.createStatement()) {
				    stmt.executeUpdate(sql);
				    System.out.println("Taula '" + tableName + "' eliminada correctament.");
				} catch (SQLException e) {
				    if (e.getErrorCode() == 1051 || e.getMessage().toLowerCase().contains("table doesn't exist")) {
				        System.out.println("La taula '" + tableName + "' no existeix i no es pot eliminar.");
				    } else {
				        System.out.println("Error en eliminar la taula: " + e.getMessage());
				    }
				} catch (Exception e) {
				    System.out.println("Error general: " + e.getMessage());
				}
			}
		}
