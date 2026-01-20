package application;

/**
 * Represents a Basic customer type that inherits from Customers.
 * Basic customers have a higher rental price compared to other tiers.
 */
public class BasicCustomer extends Customers{
	//Field variable
	private static final long serialVersionUID = 1L;
	
	/**
     * Creates a new BasicCustomer with specified details.
     * Sets the customer price to 60 credits and type to "Basic".
     */
	//Parameterized constructor
	public BasicCustomer(String customerName, String customerEmail, String customerPassword) {
		super(customerName, customerEmail, customerPassword);
		this._customerPrice = 60;
		this._customerType = "Basic";
	}
}
