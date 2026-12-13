import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;

/**
 * GuestForm
 * ---------
 * Guest management screen - full CRUD:
 *   Create = Add button        Read   = table + Search
 *   Update = Update button     Delete = Delete button
 */
class GuestForm
{
	private HotelData data;
	private HomeForm home;

	// Components are FIELDS (not local variables) so helper methods can use them
	private JFrame f1;
	private JTextField nameText, nicText, phoneText, searchText;
	private JTable table;
	private DefaultTableModel model;

	private Guest selectedGuest = null;            // the guest clicked in the table (null = none)
	private ArrayList<Guest> shownGuests = new ArrayList<Guest>(); // guests currently shown, row by row

	public GuestForm(HotelData data, HomeForm home)
	{
		this.data = data;
		this.home = home;
	}

	public void open()
	{
		f1 = new JFrame("Guest Management");
		f1.setSize(900, 620);
		// DISPOSE_ON_CLOSE closes only THIS window (not the whole program)
		f1.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		f1.getContentPane().setBackground(UiHelper.LIGHT);
		f1.setLayout(null);
		f1.setResizable(false);
		f1.setLocationRelativeTo(null);

		f1.add(UiHelper.makeTitle("Guest Management", 20, 10, 860, 40, UiHelper.NAVY));

		// ---------- input fields ----------
		f1.add(UiHelper.makeLabel("Name:", 30, 65, 80, 30, UiHelper.NAVY));
		nameText = UiHelper.makeField(110, 65, 250, 30);
		f1.add(nameText);

		f1.add(UiHelper.makeLabel("NIC:", 400, 65, 80, 30, UiHelper.NAVY));
		nicText = UiHelper.makeField(480, 65, 200, 30);
		f1.add(nicText);

		f1.add(UiHelper.makeLabel("Phone:", 30, 110, 80, 30, UiHelper.NAVY));
		phoneText = UiHelper.makeField(110, 110, 250, 30);
		f1.add(phoneText);

		f1.add(UiHelper.makeLabel("NIC: 9 digits + V/X, or 12 digits.  Phone: 10 digits, e.g. 0771234567",
				400, 110, 480, 30, UiHelper.NAVY));

		// ---------- action buttons ----------
		JButton addBtn = UiHelper.makeButton("Add", 30, 160, 120, 35);
		JButton updateBtn = UiHelper.makeButton("Update", 160, 160, 120, 35);
		JButton deleteBtn = UiHelper.makeButton("Delete", 290, 160, 120, 35);
		JButton clearBtn = UiHelper.makeButton("Clear", 420, 160, 120, 35);
		JButton backBtn = UiHelper.makeButton("Back", 740, 160, 120, 35);
		f1.add(addBtn);
		f1.add(updateBtn);
		f1.add(deleteBtn);
		f1.add(clearBtn);
		f1.add(backBtn);

		// ---------- search ----------
		f1.add(UiHelper.makeLabel("Search (name or NIC):", 30, 215, 180, 30, UiHelper.NAVY));
		searchText = UiHelper.makeField(210, 215, 220, 30);
		f1.add(searchText);
		JButton searchBtn = UiHelper.makeButton("Search", 440, 213, 100, 34);
		JButton showAllBtn = UiHelper.makeButton("Show All", 550, 213, 100, 34);
		f1.add(searchBtn);
		f1.add(showAllBtn);

		// ---------- table ----------
		String[] columns = {"Guest ID", "Name", "NIC", "Phone"};
		model = UiHelper.makeReadOnlyModel(columns);
		table = new JTable(model);
		table.setRowHeight(24);
		table.setFont(UiHelper.FIELD_FONT);
		JScrollPane scroll = new JScrollPane(table); // adds a scroll bar when needed
		scroll.setBounds(30, 260, 830, 310);
		f1.add(scroll);

		refreshTable(data.getGuests()); // show every guest at the start

		// ================= EVENT HANDLING =================

		// Clicking a table row copies that guest's details into the boxes
		table.addMouseListener(new MouseAdapter()
		{
			public void mouseClicked(MouseEvent e)
			{
				int row = table.getSelectedRow();
				if (row >= 0)
				{
					selectedGuest = shownGuests.get(row);
					nameText.setText(selectedGuest.getName());
					nicText.setText(selectedGuest.getNic());
					phoneText.setText(selectedGuest.getPhone());
				}
			}
		});

		// ADD (Create)
		addBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				if (selectedGuest != null)
				{
					JOptionPane.showMessageDialog(f1,
							"A guest is selected. Click Clear first to add a new guest.");
					return;
				}
				String name = nameText.getText().trim();
				String nic = nicText.getText().trim();
				String phone = phoneText.getText().trim();

				if (!inputIsValid(name, nic, phone, null))
				{
					return; // inputIsValid has already shown the error message
				}
				Guest g = new Guest(data.getNextGuestId(), name, nic, phone);
				if (!data.addGuest(g))
				{
					return; // the database could not save it (an error message was already shown)
				}
				refreshTable(data.getGuests());
				clearFields();
				JOptionPane.showMessageDialog(f1, "Guest added successfully. Guest ID = " + g.getGuestId());
			}
		});

		// UPDATE
		updateBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				if (selectedGuest == null)
				{
					JOptionPane.showMessageDialog(f1, "Please select a guest from the table first.");
					return;
				}
				String name = nameText.getText().trim();
				String nic = nicText.getText().trim();
				String phone = phoneText.getText().trim();

				if (!inputIsValid(name, nic, phone, selectedGuest))
				{
					return;
				}
				// Remember the old values so we can undo if the database fails
				String oldName = selectedGuest.getName();
				String oldNic = selectedGuest.getNic();
				String oldPhone = selectedGuest.getPhone();

				selectedGuest.setName(name);
				selectedGuest.setNic(nic);
				selectedGuest.setPhone(phone);
				if (!data.updateGuest(selectedGuest)) // save the change to MySQL
				{
					selectedGuest.setName(oldName);
					selectedGuest.setNic(oldNic);
					selectedGuest.setPhone(oldPhone);
					return;
				}
				refreshTable(data.getGuests());
				clearFields();
				JOptionPane.showMessageDialog(f1, "Guest updated successfully.");
			}
		});

		// DELETE
		deleteBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				if (selectedGuest == null)
				{
					JOptionPane.showMessageDialog(f1, "Please select a guest from the table first.");
					return;
				}
				if (data.guestHasReservations(selectedGuest))
				{
					JOptionPane.showMessageDialog(f1,
							"This guest has reservations and cannot be deleted.\nCancel the reservations first.",
							"Cannot Delete", JOptionPane.ERROR_MESSAGE);
					return;
				}
				int choice = JOptionPane.showConfirmDialog(f1,
						"Delete guest " + selectedGuest.getName() + "?", "Confirm Delete",
						JOptionPane.YES_NO_OPTION);
				if (choice == JOptionPane.YES_OPTION)
				{
					if (!data.deleteGuest(selectedGuest))
					{
						return;
					}
					refreshTable(data.getGuests());
					clearFields();
					JOptionPane.showMessageDialog(f1, "Guest deleted.");
				}
			}
		});

		// CLEAR
		clearBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				clearFields();
			}
		});

		// SEARCH (Read) - shows only guests whose name or NIC contains the typed text
		searchBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				String key = searchText.getText().trim().toLowerCase();
				if (key.isEmpty())
				{
					JOptionPane.showMessageDialog(f1, "Please type a name or NIC to search.");
					return;
				}
				ArrayList<Guest> found = new ArrayList<Guest>();
				for (Guest g : data.getGuests())
				{
					if (g.getName().toLowerCase().contains(key) || g.getNic().toLowerCase().contains(key))
					{
						found.add(g);
					}
				}
				refreshTable(found);
				clearFields();
				if (found.isEmpty())
				{
					JOptionPane.showMessageDialog(f1, "No guests found.");
				}
			}
		});

		// SHOW ALL
		showAllBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				searchText.setText("");
				refreshTable(data.getGuests());
				clearFields();
			}
		});

		// BACK - closing this window triggers windowClosed (below), which shows the menu again
		backBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				f1.dispose();
			}
		});

		// Runs whenever this window is closed (by Back OR by the X button)
		f1.addWindowListener(new WindowAdapter()
		{
			public void windowClosed(WindowEvent e)
			{
				home.showAgain();
			}
		});

		f1.setVisible(true);
	}

	// ---------- helper methods ----------

	// Rebuilds the table from the given list
	private void refreshTable(ArrayList<Guest> list)
	{
		model.setRowCount(0); // remove all old rows
		for (Guest g : list)
		{
			Object[] row = {g.getGuestId(), g.getName(), g.getNic(), g.getPhone()};
			model.addRow(row);
		}
		shownGuests = list; // remember which guest is on which row
	}

	// Empties the boxes and forgets the selected guest
	private void clearFields()
	{
		nameText.setText("");
		nicText.setText("");
		phoneText.setText("");
		selectedGuest = null;
		table.clearSelection();
	}

	// Checks all inputs. Shows a message and returns false for the first problem found.
	// "ignore" is the guest being edited (null when adding), so its own NIC is not a duplicate.
	private boolean inputIsValid(String name, String nic, String phone, Guest ignore)
	{
		if (name.isEmpty() || nic.isEmpty() || phone.isEmpty())
		{
			showError("Please fill in all the fields.");
			return false;
		}
		if (!Validator.isValidName(name))
		{
			showError("Name can contain only letters, spaces and dots (maximum 50 characters).");
			return false;
		}
		if (!Validator.isValidNic(nic))
		{
			showError("Invalid NIC.\nUse 9 digits followed by V or X, or 12 digits.");
			return false;
		}
		if (!Validator.isValidPhone(phone))
		{
			showError("Invalid phone number.\nUse exactly 10 digits starting with 0.");
			return false;
		}
		Guest other = data.findGuestByNic(nic);
		if (other != null && other != ignore)
		{
			showError("A guest with this NIC already exists.");
			return false;
		}
		return true;
	}

	private void showError(String message)
	{
		JOptionPane.showMessageDialog(f1, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
	}
}
