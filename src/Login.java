/**
 * Login
 * -----
 * Holds the username and password typed by the user and checks them against
 * the hard-coded receptionist account.
 *   Username: Admin      Password: Admin123
 */
class Login
{
	private String userName, password;

	public Login(String userName, String password)
	{
		this.userName = userName;
		this.password = password;
	}

	// Returns true only if BOTH match exactly (case-sensitive)
	public boolean validate()
	{
		return userName.equals("Admin") && password.equals("Admin123");
	}
}
