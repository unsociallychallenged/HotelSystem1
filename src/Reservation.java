import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Reservation
 * -----------
 * Links ONE Guest to ONE Room for a range of dates.
 * This shows ASSOCIATION between objects: a Reservation "has a" Guest and
 * "has a" Room (it stores references to those objects).
 */
class Reservation
{
	private int reservationId;
	private Guest guest;
	private Room room;
	private LocalDate checkIn;
	private LocalDate checkOut;

	public Reservation(int reservationId, Guest guest, Room room, LocalDate checkIn, LocalDate checkOut)
	{
		this.reservationId = reservationId;
		this.guest = guest;
		this.room = room;
		this.checkIn = checkIn;
		this.checkOut = checkOut;
	}

	// ---------- getters ----------
	public int getReservationId()
	{
		return reservationId;
	}

	public Guest getGuest()
	{
		return guest;
	}

	public Room getRoom()
	{
		return room;
	}

	public LocalDate getCheckIn()
	{
		return checkIn;
	}

	public LocalDate getCheckOut()
	{
		return checkOut;
	}

	// ---------- setters (used when a reservation is updated) ----------
	public void setGuest(Guest guest)
	{
		this.guest = guest;
	}

	public void setRoom(Room room)
	{
		this.room = room;
	}

	public void setCheckIn(LocalDate checkIn)
	{
		this.checkIn = checkIn;
	}

	public void setCheckOut(LocalDate checkOut)
	{
		this.checkOut = checkOut;
	}

	// Number of nights = days between check-in and check-out
	public int getNights()
	{
		return (int) ChronoUnit.DAYS.between(checkIn, checkOut);
	}

	// Total bill = nights x price per night (price comes from the room's own class)
	public double getTotal()
	{
		return room.calculateCost(getNights());
	}

	// Do the dates of this reservation clash with the dates "in" to "out"?
	// Two stays overlap when each one starts before the other one ends.
	// (A guest leaving on the 10th and another arriving on the 10th is NOT a clash.)
	public boolean overlaps(LocalDate in, LocalDate out)
	{
		return in.isBefore(checkOut) && out.isAfter(checkIn);
	}
}
