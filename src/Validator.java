import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Validator
 * ---------
 * A small utility class that holds all the input-checking rules in ONE place.
 * Every method is static, so we can call them without creating an object,
 * e.g. Validator.isValidPhone("0771234567").
 * Keeping the rules here avoids repeating the same code in every form
 * (this is called code reuse) and makes the rules easy to change later.
 */
class Validator
{
	// Returns true if the text is null or contains only spaces
	public static boolean isEmpty(String text)
	{
		return text == null || text.trim().isEmpty();
	}

	// Returns true if every character in the text is a digit (0-9)
	public static boolean isDigitsOnly(String text)
	{
		if (isEmpty(text))
		{
			return false;
		}
		for (int i = 0; i < text.length(); i++)
		{
			if (!Character.isDigit(text.charAt(i)))
			{
				return false;
			}
		}
		return true;
	}

	// A name may contain only letters, spaces and dots (e.g. "J. Perera"), max 50 characters
	public static boolean isValidName(String name)
	{
		if (isEmpty(name) || name.length() > 50)
		{
			return false;
		}
		for (int i = 0; i < name.length(); i++)
		{
			char c = name.charAt(i);
			if (!Character.isLetter(c) && c != ' ' && c != '.')
			{
				return false;
			}
		}
		return true;
	}

	// Sri Lankan mobile/phone number: exactly 10 digits and starts with 0
	public static boolean isValidPhone(String phone)
	{
		return isDigitsOnly(phone) && phone.length() == 10 && phone.startsWith("0");
	}

	// Sri Lankan NIC: old format = 9 digits + V/X, new format = 12 digits
	public static boolean isValidNic(String nic)
	{
		if (isEmpty(nic))
		{
			return false;
		}
		if (nic.length() == 12)
		{
			return isDigitsOnly(nic);
		}
		if (nic.length() == 10)
		{
			char last = Character.toUpperCase(nic.charAt(9));
			return isDigitsOnly(nic.substring(0, 9)) && (last == 'V' || last == 'X');
		}
		return false;
	}

	// Room number: digits only, at most 4 digits, and greater than 0
	public static boolean isValidRoomNo(String text)
	{
		return isDigitsOnly(text) && text.length() <= 4 && Integer.parseInt(text) > 0;
	}

	// Converts text such as "2026-12-20" into a LocalDate.
	// Returns null if the text is not a real date in yyyy-MM-dd format.
	public static LocalDate parseDate(String text)
	{
		try
		{
			return LocalDate.parse(text.trim());
		}
		catch (DateTimeParseException e)
		{
			return null;
		}
	}
}
