/**
 * DoubleRoom - a room for two people (SUB CLASS of Room).
 */
class DoubleRoom extends Room
{
	public DoubleRoom(int roomNo)
	{
		super(roomNo);
	}

	@Override
	public String getType()
	{
		return "Double";
	}

	@Override
	public double getPricePerNight()
	{
		return 12000.00;
	}
}
