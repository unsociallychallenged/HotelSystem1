/**
 * SingleRoom - a room for one person (SUB CLASS of Room).
 * It overrides the two abstract methods of Room with its own type and price.
 */
class SingleRoom extends Room
{
	public SingleRoom(int roomNo)
	{
		super(roomNo);
	}

	@Override
	public String getType()
	{
		return "Single";
	}

	@Override
	public double getPricePerNight()
	{
		return 8000.00;
	}
}
