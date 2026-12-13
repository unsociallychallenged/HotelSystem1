import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Main - the entry point of the program (Java starts running from main).
 * It creates the single HotelData object (which connects to MySQL and loads
 * the data) and then opens the login screen.
 * If MySQL cannot be reached, a clear error message is shown instead of a crash.
 */
public class Main
{
	public static void main(String[] args)
	{
		try
		{
			HotelData data = new HotelData();
			new LoginForm(data).open();
		}
		catch (SQLException e)
		{
			JOptionPane.showMessageDialog(null,
					"Could not connect to the MySQL database.\n\n"
							+ "Please check that:\n"
							+ "1. The MySQL server is running.\n"
							+ "2. The user name and password in DatabaseHelper.java are correct.\n"
							+ "3. The MySQL Connector/J .jar file has been added to the project Libraries.\n\n"
							+ "Details: " + e.getMessage(),
					"Database Connection Error", JOptionPane.ERROR_MESSAGE);
			System.exit(0);
		}
	}
}
