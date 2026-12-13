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
import java.time.temporal.ChronoUnit;

/**
 * ReservationForm
 * ---------------
 * Reservation screen - full CRUD:
 *   Create = Book    Read = table, Check Available Rooms, Calculate Total
 *   Update = Update  Delete = Cancel Reservation
 * It blocks double bookings and checks the dates before saving.
 */
class ReservationForm
{
	private HotelData data;
	private HomeForm home;

	private JFrame f1;
	private JComboBox<Guest> guestBox;
	private JComboBox<Room> roomBox;
	private JTextField checkInText, checkOutText;
	private JLabel totalLabel;
	private JTable table;
	private DefaultTableModel model;

	private Reservation selectedReservation = null;

	public ReservationForm(HotelData data, HomeForm home)
	{
		this.data = data;
		this.home = home;
	}

	public void open()
	{
		f1 = new JFrame("Reservation Management");
		f1.setSize(1000, 700);
		f1.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		f1.getContentPane().setBackground(UiHelper.LIGHT);
		f1.setLayout(null);
		f1.setResizable(false);
		f1.setLocationRelativeTo(null);

		f1.add(UiHelper.makeTitle("Reservation Management", 20, 10, 960, 40, UiHelper.NAVY));

		// ---------- guest and room drop-downs ----------
		f1.add(UiHelper.makeLabel("Guest:", 30, 65, 80, 30, UiHelper.NAVY));
		guestBox = new JComboBox<Guest>();
		guestBox.setBounds(110, 65, 340, 30);
		guestBox.setFont(UiHelper.FIELD_FONT);
		for (Guest g : data.getGuests())
		{
			guestBox.addItem(g); // each item is shown using Guest.toString()
		}
		f1.add(guestBox);

		f1.add(UiHelper.makeLabel("Room:", 490, 65, 80, 30, UiHelper.NAVY));
		roomBox = new JComboBox<Room>();
		roomBox.setBounds(560, 65, 400, 30);
		roomBox.setFont(UiHelper.FIELD_FONT);
		for (Room r : data.getRooms())
		{
			roomBox.addItem(r); // each item is shown using Room.toString()
		}
		f1.add(roomBox);

		// ---------- dates ----------
		f1.add(UiHelper.makeLabel("Check-in:", 30, 115, 80, 30, UiHelper.NAVY));
		checkInText = UiHelper.makeField(110, 115, 150, 30);
		f1.add(checkInText);

		f1.add(UiHelper.makeLabel("Check-out:", 300, 115, 90, 30, UiHelper.NAVY));
		checkOutText = UiHelper.makeField(390, 115, 150, 30);
		f1.add(checkOutText);

		f1.add(UiHelper.makeLabel("Date format: yyyy-MM-dd  (e.g. 2026-12-20)", 570, 115, 400, 30, UiHelper.NAVY));

		totalLabel = UiHelper.makeLabel("Total: -", 30, 160, 700, 30, UiHelper.NAVY);
		f1.add(totalLabel);

		// ---------- buttons: row 1 ----------
		JButton availBtn = UiHelper.makeButton("Check Available Rooms", 30, 205, 220, 35);
		JButton calcBtn = UiHelper.makeButton("Calculate Total", 260, 205, 170, 35);
		f1.add(availBtn);
		f1.add(calcBtn);

		// ---------- buttons: row 2 ----------
		JButton bookBtn = UiHelper.makeButton("Book", 30, 250, 120, 35);
		JButton updateBtn = UiHelper.makeButton("Update", 160, 250, 120, 35);
		JButton cancelBtn = UiHelper.makeButton("Cancel Reservation", 290, 250, 190, 35);
		JButton clearBtn = UiHelper.makeButton("Clear", 490, 250, 120, 35);
		JButton backBtn = UiHelper.makeButton("Back", 840, 250, 120, 35);
		f1.add(bookBtn);
		f1.add(updateBtn);
		f1.add(cancelBtn);
		f1.add(clearBtn);
		f1.add(backBtn);

		// ---------- table ----------
		String[] columns = {"ID", "Guest", "Room", "Type", "Check-in", "Check-out", "Nights", "Total (Rs.)"};
		model = UiHelper.makeReadOnlyModel(columns);
		table = new JTable(model);
		table.setRowHeight(24);
		table.setFont(UiHelper.FIELD_FONT);
		JScrollPane scroll = new JScrollPane(table);
		scroll.setBounds(30, 305, 930, 340);
		f1.add(scroll);

		refreshTable();
		clearFields(); // also puts today / tomorrow in the date boxes

		// ================= EVENT HANDLING =================

		// Clicking a row loads that reservation into the boxes
		table.addMouseListener(new MouseAdapter()
		{
			public void mouseClicked(MouseEvent e)
			{
				int row = table.getSelectedRow();
				if (row >= 0)
				{
					selectedReservation = data.getReservations().get(row);
					guestBox.setSelectedItem(selectedReservation.getGuest());
					roomBox.setSelectedItem(selectedReservation.getRoom());
					checkInText.setText(selectedReservation.getCheckIn().toString());
					checkOutText.setText(selectedReservation.getCheckOut().toString());
					totalLabel.setText("Total: -");
				}
			}
		});

		// CHECK AVAILABLE ROOMS - lists every room that is free for the chosen dates
		availBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				LocalDate[] dates = readDates(selectedReservation);
				if (dates == null)
				{
					return; // readDates already showed the error
				}
				String list = "";
				for (Room r : data.getRooms())
				{
					if (data.isRoomAvailable(r, dates[0], dates[1], null))
					{
						list = list + r.toString() + "\n";
					}
				}
				if (list.isEmpty())
				{
					JOptionPane.showMessageDialog(f1, "No rooms are available for these dates.");
				}
				else
				{
					JOptionPane.showMessageDialog(f1,
							"Rooms available from " + dates[0] + " to " + dates[1] + ":\n\n" + list,
							"Available Rooms", JOptionPane.INFORMATION_MESSAGE);
				}
			}
		});

		// CALCULATE TOTAL - shows nights and bill for the chosen room and dates
		calcBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				Room room = (Room) roomBox.getSelectedItem();
				if (room == null)
				{
					showError("There are no rooms. Please add a room first.");
					return;
				}
				LocalDate[] dates = readDates(selectedReservation);
				if (dates == null)
				{
					return;
				}
				int nights = (int) ChronoUnit.DAYS.between(dates[0], dates[1]);
				totalLabel.setText("Total: " + nights + " night(s) x Rs. "
						+ String.format("%,.2f", room.getPricePerNight())
						+ " = Rs. " + String.format("%,.2f", room.calculateCost(nights)));
			}
		});

		// BOOK (Create)
		bookBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				if (selectedReservation != null)
				{
					JOptionPane.showMessageDialog(f1,
							"A reservation is selected. Click Clear first to make a new booking.");
					return;
				}
				Guest guest = (Guest) guestBox.getSelectedItem();
				Room room = (Room) roomBox.getSelectedItem();
				if (!guestAndRoomChosen(guest, room))
				{
					return;
				}
				LocalDate[] dates = readDates(null);
				if (dates == null)
				{
					return;
				}
				// Double-booking check
				if (!data.isRoomAvailable(room, dates[0], dates[1], null))
				{
					showError("Room " + room.getRoomNo() + " is already booked for these dates.\n"
							+ "Use 'Check Available Rooms' to find a free room.");
					return;
				}
				Reservation res = new Reservation(data.getNextReservationId(), guest, room, dates[0], dates[1]);
				if (!data.addReservation(res))
				{
					return;
				}
				refreshTable();
				clearFields();
				JOptionPane.showMessageDialog(f1,
						"Reservation booked successfully!\n\nReservation ID: " + res.getReservationId()
								+ "\nNights: " + res.getNights()
								+ "\nTotal: Rs. " + String.format("%,.2f", res.getTotal()));
			}
		});

		// UPDATE
		updateBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				if (selectedReservation == null)
				{
					JOptionPane.showMessageDialog(f1, "Please select a reservation from the table first.");
					return;
				}
				Guest guest = (Guest) guestBox.getSelectedItem();
				Room room = (Room) roomBox.getSelectedItem();
				if (!guestAndRoomChosen(guest, room))
				{
					return;
				}
				LocalDate[] dates = readDates(selectedReservation);
				if (dates == null)
				{
					return;
				}
				// The reservation being edited is passed as "ignore" so it does not clash with itself
				if (!data.isRoomAvailable(room, dates[0], dates[1], selectedReservation))
				{
					showError("Room " + room.getRoomNo() + " is already booked for these dates.");
					return;
				}
				// Remember the old values so we can undo if the database fails
				Guest oldGuest = selectedReservation.getGuest();
				Room oldRoom = selectedReservation.getRoom();
				LocalDate oldIn = selectedReservation.getCheckIn();
				LocalDate oldOut = selectedReservation.getCheckOut();

				selectedReservation.setGuest(guest);
				selectedReservation.setRoom(room);
				selectedReservation.setCheckIn(dates[0]);
				selectedReservation.setCheckOut(dates[1]);
				if (!data.updateReservation(selectedReservation)) // save the change to MySQL
				{
					selectedReservation.setGuest(oldGuest);
					selectedReservation.setRoom(oldRoom);
					selectedReservation.setCheckIn(oldIn);
					selectedReservation.setCheckOut(oldOut);
					return;
				}
				refreshTable();
				clearFields();
				JOptionPane.showMessageDialog(f1, "Reservation updated successfully.");
			}
		});

		// CANCEL (Delete)
		cancelBtn.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				if (selectedReservation == null)
				{
					JOptionPane.showMessageDialog(f1, "Please select a reservation from the table first.");
					return;
				}
				int choice = JOptionPane.showConfirmDialog(f1,
						"Cancel reservation " + selectedReservation.getReservationId() + "?",
						"Confirm Cancel", JOptionPane.YES_NO_OPTION);
				if (choice == JOptionPane.YES_OPTION)
				{
					if (!data.deleteReservation(selectedReservation))
					{
						return;
					}
					refreshTable();
					clearFields();
					JOptionPane.showMessageDialog(f1, "Reservation cancelled.");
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

	// Rebuilds the table from the reservations list
	private void refreshTable()
	{
		model.setRowCount(0);
		for (Reservation r : data.getReservations())
		{
			Object[] row = {r.getReservationId(), r.getGuest().getName(), r.getRoom().getRoomNo(),
					r.getRoom().getType(), r.getCheckIn().toString(), r.getCheckOut().toString(),
					r.getNights(), String.format("%,.2f", r.getTotal())};
			model.addRow(row);
		}
	}

	// Resets the form: dates default to today -> tomorrow
	private void clearFields()
	{
		LocalDate today = LocalDate.now();
		checkInText.setText(today.toString());
		checkOutText.setText(today.plusDays(1).toString());
		totalLabel.setText("Total: -");
		if (guestBox.getItemCount() > 0)
		{
			guestBox.setSelectedIndex(0);
		}
		if (roomBox.getItemCount() > 0)
		{
			roomBox.setSelectedIndex(0);
		}
		selectedReservation = null;
		table.clearSelection();
	}

	// Makes sure a guest and a room exist and are chosen
	private boolean guestAndRoomChosen(Guest guest, Room room)
	{
		if (guest == null)
		{
			showError("There are no guests. Please add a guest first.");
			return false;
		}
		if (room == null)
		{
			showError("There are no rooms. Please add a room first.");
			return false;
		}
		return true;
	}

	// Reads and checks the two dates. Returns {checkIn, checkOut}, or null
	// (after showing an error message) if anything is wrong.
	// "editing" is the reservation being updated (null for a new booking); an existing
	// reservation that already started in the past may keep its original check-in date.
	private LocalDate[] readDates(Reservation editing)
	{
		LocalDate in = Validator.parseDate(checkInText.getText());
		LocalDate out = Validator.parseDate(checkOutText.getText());

		if (in == null || out == null)
		{
			showError("Please enter valid dates in the format yyyy-MM-dd\n(for example 2026-12-20).");
			return null;
		}
		boolean inPast = in.isBefore(LocalDate.now());
		boolean unchanged = editing != null && in.equals(editing.getCheckIn());
		if (inPast && !unchanged)
		{
			showError("Check-in date cannot be in the past.");
			return null;
		}
		if (!out.isAfter(in))
		{
			showError("Check-out date must be after the check-in date.");
			return null;
		}
		LocalDate[] dates = {in, out};
		return dates;
	}

	private void showError(String message)
	{
		JOptionPane.showMessageDialog(f1, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
	}
}
