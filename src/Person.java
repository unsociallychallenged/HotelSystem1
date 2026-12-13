/**
 * Person  (SUPER CLASS / PARENT CLASS)
 * ------------------------------------
 * Holds the details that every person in the system has: a name and a phone number.
 * Guest extends this class, so Guest automatically gets these fields and methods
 * (this is INHERITANCE - "a Guest IS-A Person").
 *
 * ENCAPSULATION: the fields are private, so other classes cannot change them
 * directly. They must use the public getters/setters.
 */
class Person
{
	private String name;
	private String phone;

	// Constructor - runs when a Person (or a subclass such as Guest) is created
	public Person(String name, String phone)
	{
		this.name = name;
		this.phone = phone;
	}

	// ---------- getters and setters ----------
	public String getName()
	{
		return name;
	}

	public void setName(String name)
	{
		this.name = name;
	}

	public String getPhone()
	{
		return phone;
	}

	public void setPhone(String phone)
	{
		this.phone = phone;
	}
}
