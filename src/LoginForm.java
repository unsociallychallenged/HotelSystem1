import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * LoginForm
 * ---------
 * The first screen. The receptionist types a username and password.
 * If they are correct the Home screen opens, otherwise an error is shown.
 */
class LoginForm
{
	private HotelData data; // shared data, passed on to the Home screen

	// Constructor receives the shared HotelData object
	public LoginForm(HotelData data)
	{
		this.data = data;
	}

	public void open()
	{
		JFrame f1 = new JFrame("Hotel Reservation System - Login");
		f1.setSize(700, 400);
		f1.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		f1.getContentPane().setBackground(UiHelper.NAVY);
		f1.setLayout(null);            // we position every component by hand
		f1.setResizable(false);        // fixed size so the layout never breaks
		f1.setLocationRelativeTo(null); // centre the window on the screen

		// ---------- title ----------
		f1.add(UiHelper.makeTitle("Grand Hotel Reservation System", 50, 20, 600, 40, UiHelper.GOLD));
		f1.add(UiHelper.makeLabel("Please log in to continue", 250, 70, 300, 30, Color.WHITE));

		// ---------- username ----------
		f1.add(UiHelper.makeLabel("User Name:", 130, 130, 150, 35, Color.WHITE));
		JTextField userText = UiHelper.makeField(300, 130, 250, 35);
		f1.add(userText);

		// ---------- password ----------
		f1.add(UiHelper.makeLabel("Password:", 130, 190, 150, 35, Color.WHITE));
		JPasswordField pwText = new JPasswordField(); // hides the typed characters
		pwText.setBounds(300, 190, 250, 35);
		pwText.setFont(UiHelper.FIELD_FONT);
		f1.add(pwText);

		// ---------- login button ----------
		JButton button = UiHelper.makeButton("Login", 270, 260, 160, 40);
		f1.add(button);
		// Pressing ENTER anywhere on the form now clicks the Login button
		f1.getRootPane().setDefaultButton(button);

		// ---------- button click (event handling) ----------
		// The anonymous ActionListener runs actionPerformed() each time the button is clicked
		button.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				String uName = userText.getText().trim();
				String pwd = new String(pwText.getPassword()).trim();

				// 1) make sure both boxes are filled
				if (uName.isEmpty() || pwd.isEmpty())
				{
					JOptionPane.showMessageDialog(f1, "Please enter both user name and password.",
							"Missing Details", JOptionPane.WARNING_MESSAGE);
					return;
				}

				// 2) check the details using the Login class
				Login l1 = new Login(uName, pwd);
				if (l1.validate())
				{
					JOptionPane.showMessageDialog(f1, "Login Successful!!");
					HomeForm home = new HomeForm(data);
					home.open();
					f1.dispose(); // close the login window
				}
				else
				{
					JOptionPane.showMessageDialog(f1, "Login Failed!! Wrong user name or password.",
							"Login Failed", JOptionPane.ERROR_MESSAGE);
					pwText.setText("");     // clear the wrong password
					pwText.requestFocus();  // put the cursor back in the password box
				}
			}
		});

		f1.setVisible(true);
	}
}
