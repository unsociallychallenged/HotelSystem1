import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * HomeForm
 * --------
 * The main menu. From here the user opens the Guest, Room or Reservation screen,
 * or logs out. While another screen is open this menu is hidden; when that
 * screen is closed it calls showAgain() to bring this menu back.
 */
class HomeForm
{
	private HotelData data;
	private JFrame f1; // a field (not a local variable) so showAgain() can use it

	public HomeForm(HotelData data)
	{
		this.data = data;
	}

	public void open()
	{
		f1 = new JFrame("Hotel Reservation System - Home");
		f1.setSize(700, 450);
		f1.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		f1.getContentPane().setBackground(UiHelper.NAVY);
		f1.setLayout(null);
		f1.setResizable(false);
		f1.setLocationRelativeTo(null);

		f1.add(UiHelper.makeTitle("Hotel Management Menu", 50, 25, 600, 40, UiHelper.GOLD));

		JButton guestBtn = UiHelper.makeButton("Manage Guests", 200, 100, 300, 50);
		JButton roomBtn = UiHelper.makeButton("Manage Rooms", 200, 170, 300, 50);
		JButton resBtn = UiHelper.makeButton("Manage Reservations", 200, 240, 300, 50);
		JButton logoutBtn = UiHelper.makeButton("Logout", 200, 330, 300, 50);
		f1.add(guestBtn);
		f1.add(roomBtn);
		f1.add(resBtn);
		f1.add(logoutBtn);

		// "this" is passed so the other screens can call showAgain() when they close
		final HomeForm self = this;

		guestBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				f1.setVisible(false);
				new GuestForm(data, self).open();
			}
		});

		roomBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				f1.setVisible(false);
				new RoomForm(data, self).open();
			}
		});

		resBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				f1.setVisible(false);
				new ReservationForm(data, self).open();
			}
		});

		logoutBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				int choice = JOptionPane.showConfirmDialog(f1, "Do you want to log out?",
						"Logout", JOptionPane.YES_NO_OPTION);
				if (choice == JOptionPane.YES_OPTION)
				{
					new LoginForm(data).open(); // open the new window first
					f1.dispose();               // then close this one
				}
			}
		});

		f1.setVisible(true);
	}

	// Called by the other screens when they are closed
	public void showAgain()
	{
		f1.setVisible(true);
	}
}
