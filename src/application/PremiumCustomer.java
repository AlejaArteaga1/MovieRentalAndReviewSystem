package application;

/**
 * Represents a Premium tier customer with the most benefits.
 */
public class PremiumCustomer extends Customers{
	// Field variable
	private static final long serialVersionUID = 1L;

	/*
	 * Parameterized constructor
	 * Sets the customer price to 20 credits and type to "Premium".
	 */
	public PremiumCustomer(String customerName, String customerEmail, String customerPassword) {
		super(customerName, customerEmail, customerPassword);
		this._customerPrice = 20;
		this._customerType = "Premium";
	}

}
