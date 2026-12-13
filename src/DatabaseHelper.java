import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import javax.swing.JOptionPane;

/**
 * DatabaseHelper
 * --------------
 * The ONLY class that talks to MySQL (using JDBC - Java Database Connectivity).
 * Every SQL statement in the program is written here, so the rest of the
 * program does not need to know any SQL.
 *
 * Tables (see hotel_db.sql):
 *   guests       (guest_id, name, nic, phone)
 *   rooms        (room_no, room_type)
 *   reservations (reservation_id, guest_id, room_no, check_in, check_out)
 *
 * The database "hotel_db" and its tables are created automatically the first
 * time the program runs.
 *
 * >>> CHANGE USER / PASSWORD BELOW TO MATCH YOUR OWN MySQL SERVER <<<
 */
class DatabaseHelper
{
	// ---------- connection settings ----------
	private static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
	private static final String DB_NAME = "hotel_db";
	private static final String OPTIONS = "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
	private static final String USER = "root";
	private static final String PASSWORD = "K14avifa";   // <-- put your MySQL password here

	// One connection is opened and then re-used by every method
	private static Connection connection = null;

	// ====================== CONNECTION ======================

	// Returns the shared connection. If it was never opened, or has been closed
	// or timed out, a fresh one is opened first.
	public static Connection getConnection() throws SQLException
	{
		if (connection == null || connection.isClosed() || !connection.isValid(2))
		{
			connection = DriverManager.getConnection(SERVER_URL + DB_NAME + OPTIONS, USER, PASSWORD);
		}
		return connection;
	}

	// Creates the database and tables if they do not exist yet.
	// Returns true if the database was created just now (first run),
	// so the caller knows to insert the sample data.
	public static boolean setupDatabase() throws SQLException
	{
		boolean firstRun;

		// Connect to the MySQL SERVER (not to a database yet) to create hotel_db.
		// try-with-resources: Java closes the connection / statement automatically.
		try (Connection server = DriverManager.getConnection(SERVER_URL + OPTIONS, USER, PASSWORD))
		{
			firstRun = !databaseExists(server);
			if (firstRun)
			{
				try (Statement st = server.createStatement())
				{
					st.executeUpdate("CREATE DATABASE " + DB_NAME);
				}
			}
		}

		// Now connect to hotel_db and create the three tables
		try (Statement st = getConnection().createStatement())
		{
			st.executeUpdate("CREATE TABLE IF NOT EXISTS guests ("
					+ "guest_id INT PRIMARY KEY, "
					+ "name VARCHAR(100) NOT NULL, "
					+ "nic VARCHAR(12) NOT NULL UNIQUE, "
					+ "phone VARCHAR(10) NOT NULL)");

			st.executeUpdate("CREATE TABLE IF NOT EXISTS rooms ("
					+ "room_no INT PRIMARY KEY, "
					+ "room_type VARCHAR(10) NOT NULL)");

			// FOREIGN KEYs make the database refuse a reservation for a guest or room that does not exist
			st.executeUpdate("CREATE TABLE IF NOT EXISTS reservations ("
					+ "reservation_id INT PRIMARY KEY, "
					+ "guest_id INT NOT NULL, "
					+ "room_no INT NOT NULL, "
					+ "check_in DATE NOT NULL, "
					+ "check_out DATE NOT NULL, "
					+ "FOREIGN KEY (guest_id) REFERENCES guests(guest_id), "
					+ "FOREIGN KEY (room_no) REFERENCES rooms(room_no))");
		}
		return firstRun;
	}

	// Checks whether hotel_db already exists on the server
	private static boolean databaseExists(Connection server) throws SQLException
	{
		String sql = "SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name = ?";
		try (PreparedStatement ps = server.prepareStatement(sql))
		{
			ps.setString(1, DB_NAME);
			try (ResultSet rs = ps.executeQuery())
			{
				rs.next();
				return rs.getInt(1) > 0;
			}
		}
	}

	// Shows a database problem to the user in a dialog box
	private static void showError(String message, SQLException e)
	{
		JOptionPane.showMessageDialog(null, message + "\n\n" + e.getMessage(),
				"Database Error", JOptionPane.ERROR_MESSAGE);
	}

	// ====================== LOADING (SELECT) ======================
	// Each load method reads a whole table and builds a list of objects.
	// A PreparedStatement is a pre-compiled SQL command; "?" marks a value that is filled in
	// separately, which also protects against SQL injection.

	public static ArrayList<Guest> loadGuests() throws SQLException
	{
		ArrayList<Guest> list = new ArrayList<Guest>();
		String sql = "SELECT guest_id, name, nic, phone FROM guests ORDER BY guest_id";
		try (PreparedStatement ps = getConnection().prepareStatement(sql);
				ResultSet rs = ps.executeQuery())
		{
			while (rs.next()) // moves to the next row; false when there are no more rows
			{
				list.add(new Guest(rs.getInt("guest_id"), rs.getString("name"),
						rs.getString("nic"), rs.getString("phone")));
			}
		}
		return list;
	}

	public static ArrayList<Room> loadRooms() throws SQLException
	{
		ArrayList<Room> list = new ArrayList<Room>();
		String sql = "SELECT room_no, room_type FROM rooms ORDER BY room_no";
		try (PreparedStatement ps = getConnection().prepareStatement(sql);
				ResultSet rs = ps.executeQuery())
		{
			while (rs.next())
			{
				// the factory method builds a SingleRoom / DoubleRoom / SuiteRoom from the type text
				list.add(Room.createRoom(rs.getInt("room_no"), rs.getString("room_type")));
			}
		}
		return list;
	}

	// Reservations only store the guest ID and room number, so we look up the
	// matching Guest and Room objects in the lists that were loaded first.
	public static ArrayList<Reservation> loadReservations(ArrayList<Guest> guests, ArrayList<Room> rooms)
			throws SQLException
	{
		ArrayList<Reservation> list = new ArrayList<Reservation>();
		String sql = "SELECT reservation_id, guest_id, room_no, check_in, check_out "
				+ "FROM reservations ORDER BY reservation_id";
		try (PreparedStatement ps = getConnection().prepareStatement(sql);
				ResultSet rs = ps.executeQuery())
		{
			while (rs.next())
			{
				Guest guest = null;
				for (Guest g : guests)
				{
					if (g.getGuestId() == rs.getInt("guest_id"))
					{
						guest = g;
					}
				}
				Room room = null;
				for (Room r : rooms)
				{
					if (r.getRoomNo() == rs.getInt("room_no"))
					{
						room = r;
					}
				}
				if (guest != null && room != null)
				{
					list.add(new Reservation(rs.getInt("reservation_id"), guest, room,
							rs.getDate("check_in").toLocalDate(), rs.getDate("check_out").toLocalDate()));
				}
			}
		}
		return list;
	}

	// ====================== GUESTS (INSERT / UPDATE / DELETE) ======================
	// Each method returns true if the database accepted the change, false if it failed.

	public static boolean insertGuest(Guest g)
	{
		String sql = "INSERT INTO guests (guest_id, name, nic, phone) VALUES (?, ?, ?, ?)";
		try (PreparedStatement ps = getConnection().prepareStatement(sql))
		{
			ps.setInt(1, g.getGuestId());
			ps.setString(2, g.getName());
			ps.setString(3, g.getNic());
			ps.setString(4, g.getPhone());
			ps.executeUpdate(); // runs INSERT / UPDATE / DELETE
			return true;
		}
		catch (SQLException e)
		{
			showError("The guest could not be saved to the database.", e);
			return false;
		}
	}

	public static boolean updateGuest(Guest g)
	{
		String sql = "UPDATE guests SET name = ?, nic = ?, phone = ? WHERE guest_id = ?";
		try (PreparedStatement ps = getConnection().prepareStatement(sql))
		{
			ps.setString(1, g.getName());
			ps.setString(2, g.getNic());
			ps.setString(3, g.getPhone());
			ps.setInt(4, g.getGuestId());
			ps.executeUpdate();
			return true;
		}
		catch (SQLException e)
		{
			showError("The guest could not be updated in the database.", e);
			return false;
		}
	}

	public static boolean deleteGuest(Guest g)
	{
		String sql = "DELETE FROM guests WHERE guest_id = ?";
		try (PreparedStatement ps = getConnection().prepareStatement(sql))
		{
			ps.setInt(1, g.getGuestId());
			ps.executeUpdate();
			return true;
		}
		catch (SQLException e)
		{
			showError("The guest could not be deleted from the database.", e);
			return false;
		}
	}

	// ====================== ROOMS (INSERT / UPDATE / DELETE) ======================

	public static boolean insertRoom(Room r)
	{
		String sql = "INSERT INTO rooms (room_no, room_type) VALUES (?, ?)";
		try (PreparedStatement ps = getConnection().prepareStatement(sql))
		{
			ps.setInt(1, r.getRoomNo());
			ps.setString(2, r.getType());
			ps.executeUpdate();
			return true;
		}
		catch (SQLException e)
		{
			showError("The room could not be saved to the database.", e);
			return false;
		}
	}

	public static boolean updateRoomType(Room r)
	{
		String sql = "UPDATE rooms SET room_type = ? WHERE room_no = ?";
		try (PreparedStatement ps = getConnection().prepareStatement(sql))
		{
			ps.setString(1, r.getType());
			ps.setInt(2, r.getRoomNo());
			ps.executeUpdate();
			return true;
		}
		catch (SQLException e)
		{
			showError("The room could not be updated in the database.", e);
			return false;
		}
	}

	public static boolean deleteRoom(Room r)
	{
		String sql = "DELETE FROM rooms WHERE room_no = ?";
		try (PreparedStatement ps = getConnection().prepareStatement(sql))
		{
			ps.setInt(1, r.getRoomNo());
			ps.executeUpdate();
			return true;
		}
		catch (SQLException e)
		{
			showError("The room could not be deleted from the database.", e);
			return false;
		}
	}

	// ====================== RESERVATIONS (INSERT / UPDATE / DELETE) ======================
	// Dates are converted with Date.valueOf(LocalDate) because JDBC uses java.sql.Date.

	public static boolean insertReservation(Reservation r)
	{
		String sql = "INSERT INTO reservations (reservation_id, guest_id, room_no, check_in, check_out) "
				+ "VALUES (?, ?, ?, ?, ?)";
		try (PreparedStatement ps = getConnection().prepareStatement(sql))
		{
			ps.setInt(1, r.getReservationId());
			ps.setInt(2, r.getGuest().getGuestId());
			ps.setInt(3, r.getRoom().getRoomNo());
			ps.setDate(4, Date.valueOf(r.getCheckIn()));
			ps.setDate(5, Date.valueOf(r.getCheckOut()));
			ps.executeUpdate();
			return true;
		}
		catch (SQLException e)
		{
			showError("The reservation could not be saved to the database.", e);
			return false;
		}
	}

	public static boolean updateReservation(Reservation r)
	{
		String sql = "UPDATE reservations SET guest_id = ?, room_no = ?, check_in = ?, check_out = ? "
				+ "WHERE reservation_id = ?";
		try (PreparedStatement ps = getConnection().prepareStatement(sql))
		{
			ps.setInt(1, r.getGuest().getGuestId());
			ps.setInt(2, r.getRoom().getRoomNo());
			ps.setDate(3, Date.valueOf(r.getCheckIn()));
			ps.setDate(4, Date.valueOf(r.getCheckOut()));
			ps.setInt(5, r.getReservationId());
			ps.executeUpdate();
			return true;
		}
		catch (SQLException e)
		{
			showError("The reservation could not be updated in the database.", e);
			return false;
		}
	}

	public static boolean deleteReservation(Reservation r)
	{
		String sql = "DELETE FROM reservations WHERE reservation_id = ?";
		try (PreparedStatement ps = getConnection().prepareStatement(sql))
		{
			ps.setInt(1, r.getReservationId());
			ps.executeUpdate();
			return true;
		}
		catch (SQLException e)
		{
			showError("The reservation could not be deleted from the database.", e);
			return false;
		}
	}
}
