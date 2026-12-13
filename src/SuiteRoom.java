/**
 * SuiteRoom - a luxury suite (SUB CLASS of Room).
 */
class SuiteRoom extends Room
{
	public SuiteRoom(int roomNo)
	{
		super(roomNo);
	}

	@Override
	public String getType()
	{
		return "Suite";
	}

	@Override
	public double getPricePerNight()
	{
		return 25000.00;
	}
}
