package es.ilerna.M0486.ra2.p1.main;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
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
			System.out.println("5. Introduir un nou student");
			System.out.println("6. Mostrar un student per ID");
			System.out.println("7. Eliminar un student per ID");
			System.out.println("8. Editar un student per ID");
			System.out.println("9. Crear procedure obtenir_alumnes_inici_cognom_vocal");
			System.out.println("10. Cridar procedure obtenir_alumnes_inici_cognom_vocal");
			System.out.println("11. EXTRA: Crear i cridar procedure avançat per lletra");
			System.out.println("12. Inserir múltiples alumnes amb transaccions");
			System.out.println("0. Sortir");
			System.out.print("Selecciona una opció: ");
			while (!sc.hasNextInt()) {
				System.out.print("Introdueix un número vàlid: ");
				sc.next();
			}
			option = sc.nextInt();
			sc.nextLine();
			;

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
			case 5:
				insertStudent();
				break;
			case 6:
				showStudent();
				break;
			case 7:
				deleteStudent();
				break;
			case 8:
				editStudent();
				break;
			case 9:
				createProcedureVocal();
				break;
			case 10:
				callProcedureVocal();
				break;
			case 11:
				createAndCallProcedureAvanzado();
				break;
			case 12:
				insertMultipleStudentsWithTransaction();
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

	public static void createProcedureVocal() {
		String sql = "CREATE PROCEDURE obtenir_alumnes_inici_cognom_vocal() " + "BEGIN "
				+ "SELECT * FROM student WHERE UPPER(SUBSTRING(surname, 1, 1)) IN ('A', 'E', 'I', 'O', 'U'); " + "END";
		try (Connection conn = connector.connector(); Statement stmt = conn.createStatement()) {
			stmt.executeUpdate(sql);
			System.out.println("Procedure 'obtenir_alumnes_inici_cognom_vocal' creat correctament.");
		} catch (SQLException e) {
			System.out.println("Error en crear el procedure: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("Error general: " + e.getMessage());
		}
	}

	public static void callProcedureVocal() {
		String sql = "CALL obtenir_alumnes_inici12_cognom_vocal()";
		try (Connection conn = connector.connector();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {
			System.out.println("Estudiants amb cognom començant per vocal:");
			while (rs.next()) {
				Student student = new Student(rs.getInt("id"), rs.getString("name"), rs.getString("surname"),
						rs.getString("email"));
				System.out.println(student.toString());
			}
		} catch (SQLException e) {
			System.out.println("Error en cridar el procedure: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("Error general: " + e.getMessage());
		}
	}

	public static void createAndCallProcedureAvanzado() {
		System.out.print("Introdueix la lletra inicial del cognom: ");
		String letter = sc.next().toUpperCase();
		String createSql = "CREATE PROCEDURE obtenir_alumnes_per_lletra(IN lletra CHAR(1)) " + "BEGIN "
				+ "SELECT * FROM student WHERE UPPER(SUBSTRING(surname, 1, 1)) = lletra; " + "END";
		try (Connection conn = connector.connector(); Statement stmt = conn.createStatement()) {
			stmt.executeUpdate(createSql);
			System.out.println("Procedure avançat 'obtenir_alumnes_per_lletra' creat correctament.");
		} catch (SQLException e) {
			if (e.getErrorCode() != 1304) {
				System.out.println("Error en crear el procedure avançat: " + e.getMessage());
				return;
			}
		} catch (Exception e) {
			System.out.println("Error general en crear: " + e.getMessage());
			return;
		}
		String callSql = "CALL obtenir_alumnes_per_lletra(?)";
		try (Connection conn = connector.connector(); PreparedStatement pstmt = conn.prepareStatement(callSql)) {
			pstmt.setString(1, letter);
			ResultSet rs = pstmt.executeQuery();
			System.out.println("Estudiants amb cognom començant per '" + letter + "':");
			while (rs.next()) {
				Student student = new Student(rs.getInt("id"), rs.getString("name"), rs.getString("surname"),
						rs.getString("email"));
				System.out.println(student.toString());
			}
		} catch (SQLException e) {
			System.out.println("Error en cridar el procedure avançat: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("Error general: " + e.getMessage());
		}
	}

	public static void createTable() {
		String sql = "CREATE TABLE IF NOT EXISTS student (" + "id INT PRIMARY KEY AUTO_INCREMENT, "
				+ "name VARCHAR(50), " + "surname VARCHAR(50))";

		try (Connection conn = connector.connector(); Statement stmt = conn.createStatement()) {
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

		try (Connection conn = connector.connector(); Statement stmt = conn.createStatement()) {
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

		try (Connection conn = connector.connector(); Statement stmt = conn.createStatement()) {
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

		try (Connection conn = connector.connector(); Statement stmt = conn.createStatement()) {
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

	public static void insertStudent() {
		System.out.print("Introdueix l'ID del nou student: ");
		int id = sc.nextInt();
		sc.nextLine();
		System.out.print("Introdueix el nom: ");
		String name = sc.nextLine();
		System.out.print("Introdueix el cognom: ");
		String surname = sc.nextLine();
		System.out.print("Introdueix l'email: ");
		String email = sc.nextLine();

		String sql = "INSERT INTO student (id, name, surname, email) VALUES (?, ?, ?, ?)";

		try (Connection conn = connector.connector(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, id);
			pstmt.setString(2, name);
			pstmt.setString(3, surname);
			pstmt.setString(4, email);
			int rows = pstmt.executeUpdate();
			if (rows > 0) {
				System.out.println("Student inserit correctament.");
			}
		} catch (SQLException e) {
			if (e.getErrorCode() == 1062) {
				System.out.println("L'ID ja existeix. No s'ha inserit el student.");
			} else {
				System.out.println("Error en inserir el student: " + e.getMessage());
			}
		} catch (Exception e) {
			System.out.println("Error general: " + e.getMessage());
		}
	}

	public static void showStudent() {
		System.out.print("Introdueix l'ID del student a mostrar: ");
		int id = sc.nextInt();

		String sql = "SELECT * FROM student WHERE id = ?";

		try (Connection conn = connector.connector(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, id);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				Student student = new Student(rs.getInt("id"), rs.getString("name"), rs.getString("surname"),
						rs.getString("email"));
				System.out.println(student.toString());
			} else {
				System.out.println("No existeix cap student amb aquest ID.");
			}
		} catch (SQLException e) {
			System.out.println("Error en mostrar el student: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("Error general: " + e.getMessage());
		}
	}

	public static void deleteStudent() {
		System.out.print("Introdueix l'ID del student a eliminar: ");
		int id = sc.nextInt();

		String sql = "DELETE FROM student WHERE id = ?";

		try (Connection conn = connector.connector(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, id);
			int rows = pstmt.executeUpdate();
			if (rows > 0) {
				System.out.println("Student eliminat correctament.");
			} else {
				System.out.println("No existeix cap student amb aquest ID.");
			}
		} catch (SQLException e) {
			System.out.println("Error en eliminar el student: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("Error general: " + e.getMessage());
		}
	}

	public static void editStudent() {
		System.out.print("Introdueix l'ID del student a editar: ");
		int id = sc.nextInt();
		sc.nextLine();

		String checkSql = "SELECT * FROM student WHERE id = ?";
		try (Connection conn = connector.connector(); PreparedStatement checkPstmt = conn.prepareStatement(checkSql)) {
			checkPstmt.setInt(1, id);
			ResultSet rs = checkPstmt.executeQuery();
			if (!rs.next()) {
				System.out.println("No existeix cap student amb aquest ID.");
				return;
			}
		} catch (SQLException e) {
			System.out.println("Error en comprovar el student: " + e.getMessage());
			return;
		} catch (Exception e) {
			System.out.println("Error general: " + e.getMessage());
			return;
		}

		System.out.println("Quin camp vols editar? (name, surname, email): ");
		String field = sc.nextLine().toLowerCase();
		if (!field.equals("name") && !field.equals("surname") && !field.equals("email")) {
			System.out.println("Camp no vàlid.");
			return;
		}

		System.out.print("Introdueix el nou valor: ");
		String newValue = sc.nextLine();

		String sql = "UPDATE student SET " + field + " = ? WHERE id = ?";

		try (Connection conn = connector.connector(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, newValue);
			pstmt.setInt(2, id);
			int rows = pstmt.executeUpdate();
			if (rows > 0) {
				System.out.println("Student editat correctament.");
			}
		} catch (SQLException e) {
			System.out.println("Error en editar el student: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("Error general: " + e.getMessage());
		}
	}

	public static void insertMultipleStudentsWithTransaction() {
		System.out.print("Quants alumnes vols registrar? ");
		int n = sc.nextInt();
		sc.nextLine();
		System.out.print("IDs: ");
		String[] idsStr = sc.nextLine().split(",");
		if (idsStr.length != n) {
			System.out.println("Error: El nombre d'IDs no coincideix amb " + n + ".");
			return;
		}
		System.out.print("Noms: ");
		String[] names = sc.nextLine().split(",");
		if (names.length != n) {
			System.out.println("Error: El nombre de noms no coincideix amb " + n + ".");
			return;
		}
		System.out.print("Cognoms: ");
		String[] surnames = sc.nextLine().split(",");
		if (surnames.length != n) {
			System.out.println("Error: El nombre de cognoms no coincideix amb " + n + ".");
			return;
		}
		System.out.print("Emails: ");
		String[] emails = sc.nextLine().split(",");
		if (emails.length != n) {
			System.out.println("Error: El nombre d'emails no coincideix amb " + n + ".");
			return;
		}
		Savepoint savepoint = null;
		try (Connection conn = connector.connector()) {
			conn.setAutoCommit(false);
			savepoint = conn.setSavepoint("backupPoint");
			String sql = "INSERT INTO student (id, name, surname, email) VALUES (?, ?, ?, ?)";
			try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
				for (int i = 0; i < n; i++) {
					int id = Integer.parseInt(idsStr[i].trim());
					String name = names[i].trim();
					String surname = surnames[i].trim();
					String email = emails[i].trim();
					pstmt.setInt(1, id);
					pstmt.setString(2, name);
					pstmt.setString(3, surname);
					pstmt.setString(4, email);
					pstmt.executeUpdate();
				}
			}
			conn.commit();
			System.out.println("Tots els alumnes inserits correctament en una transacció.");
		} catch (SQLException e) {
			try {
				if (savepoint != null) {
					connector.connector().rollback(savepoint);
					System.out.println("Error durant la inserció. S'ha fet ROLLBACK. Cap alumne inserit. Error: "
							+ e.getMessage());
				}
			} catch (SQLException rollbackEx) {
				System.out.println("Error en fer ROLLBACK: " + rollbackEx.getMessage());
			} catch (Exception ex) {
				System.out.println("Error general en ROLLBACK: " + ex.getMessage());
			}
		} catch (Exception e) {
			System.out.println("Error general: " + e.getMessage());
		} finally {
			try {
				connector.connector().setAutoCommit(true);
			} catch (SQLException e) {
				System.out.println("Error en restaurar auto-commit: " + e.getMessage());
			} catch (Exception e) {
				System.out.println("Error general en restaurar: " + e.getMessage());
			}
		}
	}
}