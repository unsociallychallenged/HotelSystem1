import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * HotelData
 * ---------
 * The "data store" of the whole application. It owns the three lists
 * (guests, rooms, reservations) and contains the business rules, such as
 * "is this room free on these dates?".
 *
 * HOW THE DATABASE IS USED
 *  - When the program starts, the lists are LOADED from MySQL.
 *  - Every add / update / delete is first saved to MySQL (through DatabaseHelper)
 *    and only if that succeeds is the list changed too.
 *  So the lists always match the database, and the data is still there next time.
 *
 * ONE HotelData object is created in Main and passed to every screen, so all
 * screens see exactly the same data.
 *
 * ENCAPSULATION: the lists are private. Screens change them only through
 * the public methods below.
 */
class HotelData
{
	private ArrayList<Guest> guests;
	private ArrayList<Room> rooms;
	private ArrayList<Reservation> reservations;

	private int nextGuestId = 1;
	private int nextReservationId = 1;

	// Constructor - sets up the database, then loads everything from it.
	// "throws SQLException" means: if MySQL cannot be reached, the caller (Main) must handle it.
	public HotelData() throws SQLException
	{
		boolean firstRun = DatabaseHelper.setupDatabase();
		if (firstRun)
		{
			addSampleData(); // only the very first time, so the system is not empty
		}

		// Load the tables into the lists (guests and rooms first, because reservations need them)
		guests = DatabaseHelper.loadGuests();
		rooms = DatabaseHelper.loadRooms();
		reservations = DatabaseHelper.loadReservations(guests, rooms);

		// Continue the ID numbers after the highest ID already in the database
		for (Guest g : guests)
		{
			if (g.getGuestId() >= nextGuestId)
			{
				nextGuestId = g.getGuestId() + 1;
			}
		}
		for (Reservation r : reservations)
		{
			if (r.getReservationId() >= nextReservationId)
			{
				nextReservationId = r.getReservationId() + 1;
			}
		}
	}

	// Inserts the sample guests, rooms and bookings straight into the database
	private void addSampleData()
	{
		Guest g1 = new Guest(1, "Nimal Perera", "901234567V", "0771234567");
		Guest g2 = new Guest(2, "Kamala Silva", "199512345678", "0712345678");
		Guest g3 = new Guest(3, "John Smith", "851234567X", "0701234567");
		DatabaseHelper.insertGuest(g1);
		DatabaseHelper.insertGuest(g2);
		DatabaseHelper.insertGuest(g3);

		Room r101 = new SingleRoom(101);
		Room r201 = new DoubleRoom(201);
		DatabaseHelper.insertRoom(r101);
		DatabaseHelper.insertRoom(new SingleRoom(102));
		DatabaseHelper.insertRoom(r201);
		DatabaseHelper.insertRoom(new DoubleRoom(202));
		DatabaseHelper.insertRoom(new SuiteRoom(301));
		DatabaseHelper.insertRoom(new SuiteRoom(302));

		// Sample bookings use dates relative to today so they are never in the past
		LocalDate today = LocalDate.now();
		DatabaseHelper.insertReservation(new Reservation(1, g1, r101, today.plusDays(1), today.plusDays(4)));
		DatabaseHelper.insertReservation(new Reservation(2, g2, r201, today.plusDays(2), today.plusDays(5)));
	}

	// ====================== LIST GETTERS ======================
	public ArrayList<Guest> getGuests()
	{
		return guests;
	}

	public ArrayList<Room> getRooms()
	{
		return rooms;
	}

	public ArrayList<Reservation> getReservations()
	{
		return reservations;
	}

	// ====================== ID GENERATORS ======================
	// Returns the current number, then increases it by 1 (post-increment)
	public int getNextGuestId()
	{
		return nextGuestId++;
	}

	public int getNextReservationId()
	{
		return nextReservationId++;
	}

	// ====================== GUEST METHODS ======================
	// Each add / update / delete method returns true only if the database change worked.

	public boolean addGuest(Guest guest)
	{
		if (DatabaseHelper.insertGuest(guest))
		{
			guests.add(guest);
			return true;
		}
		return false;
	}

	// The guest object has already been changed by the screen; this saves it to MySQL
	public boolean updateGuest(Guest guest)
	{
		return DatabaseHelper.updateGuest(guest);
	}

	public boolean deleteGuest(Guest guest)
	{
		if (DatabaseHelper.deleteGuest(guest))
		{
			guests.remove(guest);
			return true;
		}
		return false;
	}

	// Finds a guest by NIC, or returns null if there is none
	public Guest findGuestByNic(String nic)
	{
		for (Guest g : guests)
		{
			if (g.getNic().equalsIgnoreCase(nic))
			{
				return g;
			}
		}
		return null;
	}

	// A guest with bookings must not be deleted
	public boolean guestHasReservations(Guest guest)
	{
		for (Reservation r : reservations)
		{
			if (r.getGuest() == guest)
			{
				return true;
			}
		}
		return false;
	}

	// ====================== ROOM METHODS ======================
	public boolean addRoom(Room room)
	{
		if (DatabaseHelper.insertRoom(room))
		{
			rooms.add(room);
			return true;
		}
		return false;
	}

	public boolean deleteRoom(Room room)
	{
		if (DatabaseHelper.deleteRoom(room))
		{
			rooms.remove(room);
			return true;
		}
		return false;
	}

	// Replaces an old room object with a new one in the same list position.
	// (Needed because the room TYPE is decided by the class of the object.)
	public boolean replaceRoom(Room oldRoom, Room newRoom)
	{
		if (DatabaseHelper.updateRoomType(newRoom))
		{
			int index = rooms.indexOf(oldRoom);
			rooms.set(index, newRoom);
			return true;
		}
		return false;
	}

	// Finds a room by its number, or returns null if there is none
	public Room findRoom(int roomNo)
	{
		for (Room r : rooms)
		{
			if (r.getRoomNo() == roomNo)
			{
				return r;
			}
		}
		return null;
	}

	public boolean roomHasReservations(Room room)
	{
		for (Reservation r : reservations)
		{
			if (r.getRoom().getRoomNo() == room.getRoomNo())
			{
				return true;
			}
		}
		return false;
	}

	// ====================== RESERVATION METHODS ======================
	public boolean addReservation(Reservation reservation)
	{
		if (DatabaseHelper.insertReservation(reservation))
		{
			reservations.add(reservation);
			return true;
		}
		return false;
	}

	// The reservation object has already been changed by the screen; this saves it to MySQL
	public boolean updateReservation(Reservation reservation)
	{
		return DatabaseHelper.updateReservation(reservation);
	}

	public boolean deleteReservation(Reservation reservation)
	{
		if (DatabaseHelper.deleteReservation(reservation))
		{
			reservations.remove(reservation);
			return true;
		}
		return false;
	}

	// KEY BUSINESS RULE - prevents double booking.
	// Returns true if the room has no other reservation overlapping in..out.
	// "ignore" is the reservation being edited (so it does not clash with itself);
	// pass null when making a brand-new booking.
	public boolean isRoomAvailable(Room room, LocalDate in, LocalDate out, Reservation ignore)
	{
		for (Reservation r : reservations)
		{
			if (r == ignore)
			{
				continue; // skip the reservation we are editing
			}
			if (r.getRoom().getRoomNo() == room.getRoomNo() && r.overlaps(in, out))
			{
				return false;
			}
		}
		return true;
	}
}
