package application;

/**
 * Represents a Medium tier customer with intermediate benefits.
 */
public class MediumCustomer extends Customers {
	// Field variable
	private static final long serialVersionUID = 1L;

	/**
	 * Creates a new MediumCustomer parameterized constructor. Sets the customer
	 * price to 40 credits and type to "Medium".
	 */
	public MediumCustomer(String customerName, String customerEmail, String customerPassword) {
		super(customerName, customerEmail, customerPassword);
		this._customerPrice = 40;
		this._customerType = "Medium";
	}

}

 
