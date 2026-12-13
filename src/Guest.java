/**
 * Guest  (SUB CLASS / CHILD CLASS of Person)
 * ------------------------------------------
 * A hotel guest. It inherits name and phone from Person and adds its own
 * data: a guest ID and an NIC number.
 */
class Guest extends Person
{
	private int guestId;
	private String nic;

	public Guest(int guestId, String name, String nic, String phone)
	{
		super(name, phone);          // call the parent (Person) constructor
		this.guestId = guestId;
		this.nic = nic.toUpperCase(); // store NIC in capitals so "123456789v" = "123456789V"
	}

	public int getGuestId()
	{
		return guestId;
	}

	public String getNic()
	{
		return nic;
	}

	public void setNic(String nic)
	{
		this.nic = nic.toUpperCase();
	}

	// toString() is inherited from Java's Object class and we OVERRIDE it here.
	// The combo box in the reservation screen calls it to decide what text to show.
	@Override
	public String toString()
	{
		return guestId + " - " + getName();
	}
}
