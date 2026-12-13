/**
 * Room  (ABSTRACT SUPER CLASS)
 * ----------------------------
 * Represents any hotel room. It is ABSTRACT, which means we can never write
 * "new Room(...)" - we can only create a specific kind of room
 * (SingleRoom, DoubleRoom or SuiteRoom) that EXTENDS this class.
 *
 * The two abstract methods have no body here. Every subclass is FORCED to
 * provide its own version (this is POLYMORPHISM through method overriding):
 * when we call room.getPricePerNight() Java automatically runs the version that
 * belongs to the real type of the object (single, double or suite).
 */
abstract class Room
{
	private int roomNo;

	public Room(int roomNo)
	{
		this.roomNo = roomNo;
	}

	public int getRoomNo()
	{
		return roomNo;
	}

	// Abstract methods - each subclass must override them
	public abstract String getType();

	public abstract double getPricePerNight();

	// A normal (concrete) method shared by all rooms.
	// It calls getPricePerNight(), so the correct price is used for each room type.
	public double calculateCost(int nights)
	{
		return nights * getPricePerNight();
	}

	// A static "factory" method: builds the right kind of room from a type name.
	// It lets the forms create rooms without knowing the subclasses in detail.
	public static Room createRoom(int roomNo, String type)
	{
		if (type.equals("Double"))
		{
			return new DoubleRoom(roomNo);
		}
		else if (type.equals("Suite"))
		{
			return new SuiteRoom(roomNo);
		}
		else
		{
			return new SingleRoom(roomNo);
		}
	}

	// Text used by the combo box in the reservation screen
	@Override
	public String toString()
	{
		return "Room " + roomNo + " (" + getType() + ") - Rs. " + String.format("%,.2f", getPricePerNight());
	}
}
