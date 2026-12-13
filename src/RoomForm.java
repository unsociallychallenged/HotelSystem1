import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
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
import java.time.LocalDate;

/**
 * RoomForm
 * --------
 * Room management screen - full CRUD for rooms.
 * The price is NOT typed in: it comes from the room type (Single / Double / Suite),
 * because each subclass of Room decides its own price (polymorphism).
 */
class RoomForm
{
	private HotelData data;
	private HomeForm home;

	private JFrame f1;
	private JTextField roomNoText;
	private JComboBox<String> typeBox;
	private JLabel priceLabel;
	private JTable table;
	private DefaultTableModel model;

	private Room selectedRoom = null;

	public RoomForm(HotelData data, HomeForm home)
	{
		this.data = data;
		this.home = home;
	}

	public void open()
	{
		f1 = new JFrame("Room Management");
		f1.setSize(900, 560);
		f1.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		f1.getContentPane().setBackground(UiHelper.LIGHT);
		f1.setLayout(null);
		f1.setResizable(false);
		f1.setLocationRelativeTo(null);

		f1.add(UiHelper.makeTitle("Room Management", 20, 10, 860, 40, UiHelper.NAVY));

		// ---------- input fields ----------
		f1.add(UiHelper.makeLabel("Room No:", 30, 65, 100, 30, UiHelper.NAVY));
		roomNoText = UiHelper.makeField(130, 65, 150, 30);
		f1.add(roomNoText);

		f1.add(UiHelper.makeLabel("Room Type:", 330, 65, 100, 30, UiHelper.NAVY));
		String[] types = {"Single", "Double", "Suite"};
		typeBox = new JComboBox<String>(types); // drop-down list
		typeBox.setBounds(430, 65, 150, 30);
		typeBox.setFont(UiHelper.FIELD_FONT);
		f1.add(typeBox);

		priceLabel = UiHelper.makeLabel("", 610, 65, 270, 30, UiHelper.NAVY);
		f1.add(priceLabel);
		showPrice(); // show the price of the first type

		// ---------- buttons ----------
		JButton addBtn = UiHelper.makeButton("Add", 30, 115, 120, 35);
		JButton updateBtn = UiHelper.makeButton("Update Type", 160, 115, 140, 35);
		JButton deleteBtn = UiHelper.makeButton("Delete", 310, 115, 120, 35);
		JButton clearBtn = UiHelper.makeButton("Clear", 440, 115, 120, 35);
		JButton backBtn = UiHelper.makeButton("Back", 740, 115, 120, 35);
		f1.add(addBtn);
		f1.add(updateBtn);
		f1.add(deleteBtn);
		f1.add(clearBtn);
		f1.add(backBtn);

		// ---------- table ----------
		String[] columns = {"Room No", "Type", "Price per Night (Rs.)", "Status Today"};
		model = UiHelper.makeReadOnlyModel(columns);
		table = new JTable(model);
		table.setRowHeight(24);
		table.setFont(UiHelper.FIELD_FONT);
		JScrollPane scroll = new JScrollPane(table);
		scroll.setBounds(30, 170, 830, 330);
		f1.add(scroll);

		refreshTable();

		// ================= EVENT HANDLING =================

		// Changing the type in the drop-down updates the price label
		typeBox.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				showPrice();
			}
		});

		// Clicking a row loads that room into the boxes
		table.addMouseListener(new MouseAdapter()
		{
			public void mouseClicked(MouseEvent e)
			{
				int row = table.getSelectedRow();
				if (row >= 0)
				{
					// rooms are shown in list order, so row number = list position
					selectedRoom = data.getRooms().get(row);
					roomNoText.setText(String.valueOf(selectedRoom.getRoomNo()));
					roomNoText.setEditable(false); // room number cannot be changed
					typeBox.setSelectedItem(selectedRoom.getType());
				}
			}
		});

		// ADD
		addBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				if (selectedRoom != null)
				{
					JOptionPane.showMessageDialog(f1, "A room is selected. Click Clear first to add a new room.");
					return;
				}
				String text = roomNoText.getText().trim();
				if (!Validator.isValidRoomNo(text))
				{
					showError("Room number must be a whole number between 1 and 9999.");
					return;
				}
				int roomNo = Integer.parseInt(text);
				if (data.findRoom(roomNo) != null)
				{
					showError("Room " + roomNo + " already exists.");
					return;
				}
				String type = (String) typeBox.getSelectedItem();
				// the factory builds the correct subclass; addRoom saves it to MySQL and the list
				if (!data.addRoom(Room.createRoom(roomNo, type)))
				{
					return;
				}
				refreshTable();
				clearFields();
				JOptionPane.showMessageDialog(f1, "Room " + roomNo + " added successfully.");
			}
		});

		// UPDATE TYPE
		updateBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				if (selectedRoom == null)
				{
					JOptionPane.showMessageDialog(f1, "Please select a room from the table first.");
					return;
				}
				if (data.roomHasReservations(selectedRoom))
				{
					showError("Room " + selectedRoom.getRoomNo()
							+ " has reservations, so its type cannot be changed.");
					return;
				}
				String type = (String) typeBox.getSelectedItem();
				if (type.equals(selectedRoom.getType()))
				{
					JOptionPane.showMessageDialog(f1, "The room is already of type " + type + ".");
					return;
				}
				// A room's type is decided by its class, so we replace the old object with a new one
				Room newRoom = Room.createRoom(selectedRoom.getRoomNo(), type);
				if (!data.replaceRoom(selectedRoom, newRoom))
				{
					return;
				}
				refreshTable();
				clearFields();
				JOptionPane.showMessageDialog(f1, "Room type updated successfully.");
			}
		});

		// DELETE
		deleteBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				if (selectedRoom == null)
				{
					JOptionPane.showMessageDialog(f1, "Please select a room from the table first.");
					return;
				}
				if (data.roomHasReservations(selectedRoom))
				{
					showError("Room " + selectedRoom.getRoomNo()
							+ " has reservations and cannot be deleted.\nCancel the reservations first.");
					return;
				}
				int choice = JOptionPane.showConfirmDialog(f1,
						"Delete room " + selectedRoom.getRoomNo() + "?", "Confirm Delete",
						JOptionPane.YES_NO_OPTION);
				if (choice == JOptionPane.YES_OPTION)
				{
					if (!data.deleteRoom(selectedRoom))
					{
						return;
					}
					refreshTable();
					clearFields();
					JOptionPane.showMessageDialog(f1, "Room deleted.");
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

		// BACK
		backBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				f1.dispose();
			}
		});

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

	// Shows the price of the type currently chosen in the drop-down.
	// We create a temporary room just to ask it for its price (polymorphism).
	private void showPrice()
	{
		String type = (String) typeBox.getSelectedItem();
		Room temp = Room.createRoom(0, type);
		priceLabel.setText("Price per night: Rs. " + String.format("%,.2f", temp.getPricePerNight()));
	}

	// Rebuilds the table from the rooms list
	private void refreshTable()
	{
		model.setRowCount(0);
		LocalDate today = LocalDate.now();
		for (Room r : data.getRooms())
		{
			// Is the room free for tonight? (today -> tomorrow)
			boolean free = data.isRoomAvailable(r, today, today.plusDays(1), null);
			Object[] row = {r.getRoomNo(), r.getType(), String.format("%,.2f", r.getPricePerNight()),
					free ? "Available" : "Occupied"};
			model.addRow(row);
		}
	}

	private void clearFields()
	{
		roomNoText.setText("");
		roomNoText.setEditable(true);
		typeBox.setSelectedIndex(0);
		selectedRoom = null;
		table.clearSelection();
	}

	private void showError(String message)
	{
		JOptionPane.showMessageDialog(f1, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
	}
}
