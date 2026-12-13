import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Font;

/**
 * UiHelper
 * --------
 * Shared colours, fonts and "factory" methods that build labels, buttons and
 * text fields. Every screen calls these instead of repeating the same 5-6 lines,
 * so all screens look the same and the code stays short.
 */
class UiHelper
{
	public static final Color NAVY = new Color(25, 42, 86);      // dark blue
	public static final Color GOLD = new Color(255, 200, 60);    // gold
	public static final Color LIGHT = new Color(240, 244, 250);  // light grey-blue
	public static final Color BLUE = new Color(46, 92, 184);     // button colour (visible on dark AND light screens)

	public static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 28);
	public static final Font LABEL_FONT = new Font("Arial", Font.BOLD, 14);
	public static final Font FIELD_FONT = new Font("Arial", Font.PLAIN, 14);

	// Creates a bold label at the given position and colour
	public static JLabel makeLabel(String text, int x, int y, int w, int h, Color colour)
	{
		JLabel label = new JLabel(text, SwingConstants.LEFT);
		label.setBounds(x, y, w, h);
		label.setFont(LABEL_FONT);
		label.setForeground(colour);
		return label;
	}

	// Creates a big centred title label
	public static JLabel makeTitle(String text, int x, int y, int w, int h, Color colour)
	{
		JLabel label = new JLabel(text, SwingConstants.CENTER);
		label.setBounds(x, y, w, h);
		label.setFont(TITLE_FONT);
		label.setForeground(colour);
		return label;
	}

	// Creates a text field at the given position
	public static JTextField makeField(int x, int y, int w, int h)
	{
		JTextField field = new JTextField();
		field.setBounds(x, y, w, h);
		field.setFont(FIELD_FONT);
		return field;
	}

	// Creates a blue button with white text
	public static JButton makeButton(String text, int x, int y, int w, int h)
	{
		JButton button = new JButton(text);
		button.setBounds(x, y, w, h);
		button.setBackground(BLUE);
		button.setForeground(Color.WHITE);
		button.setFont(LABEL_FONT);
		button.setOpaque(true);          // needed on macOS so the colour shows
		button.setBorderPainted(false);  // needed on macOS so the colour shows
		button.setFocusPainted(false);
		return button;
	}

	// Creates a table model whose cells cannot be edited by typing in the table.
	// "new DefaultTableModel(...) { ... }" is an ANONYMOUS SUBCLASS: we inherit
	// from DefaultTableModel and OVERRIDE isCellEditable to always return false.
	public static DefaultTableModel makeReadOnlyModel(String[] columns)
	{
		return new DefaultTableModel(columns, 0)
		{
			@Override
			public boolean isCellEditable(int row, int column)
			{
				return false;
			}
		};
	}
}
