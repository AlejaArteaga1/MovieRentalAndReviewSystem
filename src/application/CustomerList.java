package application;

import java.io.*;
import java.util.ArrayList;
import java.util.regex.Pattern;

/**
 * Manages a list of customers with registration, login, and upgrade functionality.
 * Implements the Singleton pattern.
 */
public class CustomerList {
	// Field variables
	private ArrayList<Customers> _customers;
	private static final String _filepath = "CustomersRecords.ser";
	private static CustomerList _instance;

	// Parameterized constructor
	public CustomerList() {
		this._customers = new ArrayList<>();
	}

	/**
	 * Validates if an email address has the correct format.
	 * @param email The email address to validate
	 * @return true if valid, false otherwise
	 */
	public boolean isValidEmail(String email) {
		if (email == null || email.isEmpty())
			return false;

		String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
		return Pattern.matches(regex, email);
	}

	/**
	 * Validates if a password meets minimum requirements.
	 * @param password The password to validate
	 * @return true if valid, false otherwise
	 */
	public boolean isValidPassword(String password) {
		if (password == null || password.isEmpty() || password.length() < 6)
			return false;
		return true;
	}

	/**
	 * Saves the customer list to a file.
	 */
	public String SaveCustomer() {
		try {
			ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(_filepath));
			out.writeObject(_customers);
			out.close();
		} catch (IOException e) {
			return "Error when saving to file";
		}
		return "Customer successfully added";

	}

	/**
	 * Processes customer registration with validation checks.
	 * @param _customerName Customer's name
	 * @param _customerEmail Customer's email
	 * @param _customerPassword Customer's password
	 * @throws MovieRentalExceptions If validation fails
	 */
	public void registrationForm(String _customerName, String _customerEmail, String _customerPassword)
			throws MovieRentalExceptions {

		for (Customers c : _customers) {
			if (c.get_customerEmail().equals(_customerEmail)) {
				throw new MovieRentalExceptions("This email address is already in use.");
			}
		}
		if (!(isValidEmail(_customerEmail))) {
			throw new MovieRentalExceptions("This email address needs to match the correct format.");
		}
		if (!(isValidPassword(_customerPassword))) {
			throw new MovieRentalExceptions("The password should be at least 6 characters long.");
		}
		_customers.add(new BasicCustomer(_customerName, _customerEmail, _customerPassword));
		SaveCustomer();
	}

	/**
	 * Checks if a customer should be upgraded based on their comment count.
	 */
	public void customerType(Customers customer) {
		if (customer == null) return;

		for (int i = 0; i < _customers.size(); i++) {
			Customers c = _customers.get(i);
			if (c.get_customerEmail().equals(customer.get_customerEmail())) {

				if (c instanceof BasicCustomer && c.get_commentsCounter() >= 5) {
					upgradeCustomerToMedium(c.get_customerEmail());
				} 
				else if (c instanceof MediumCustomer && c.get_commentsCounter() >= 10) {
					upgradeCustomerToPremium(c.get_customerEmail());
				}
				break;
			}
		}
		SaveCustomer();
	}


	/**
	 * Upgrades a customer to Medium tier if eligible.
	 * @param customerEmail Email of the customer to upgrade
	 * @return true if upgrade was successful, false otherwise
	 */
	public boolean upgradeCustomerToMedium(String customerEmail) {

		String loadResult = ReadCustomer();
		if (!loadResult.contains("successfully")) {
			System.err.println("Error loading customers: " + loadResult);

			return false;
		}

		for (int i = 0; i < _customers.size(); i++) {
			Customers customer = _customers.get(i);

			if (customer.get_customerEmail().equalsIgnoreCase(customerEmail)) {

				if (customer instanceof MediumCustomer) {
					return false;
				}

				//Creates new Medium client
				MediumCustomer upgraded = new MediumCustomer(
						customer.get_customerName(),
						customer.get_customerEmail(),
						customer.get_customerPassword()
						);

				upgraded.set_customerCredits(customer.get_customerCredits());
				upgraded._commentsCounter = customer.get_commentsCounter();

				_customers.set(i, upgraded);

				if (SaveCustomer().contains("successfully")) {
					SaveCustomer(); 
					return true;
				} else {
					System.err.println("Error saving changes");
					return false;
				}
			}
		}
		return false;
	}

	/**
	 * Upgrades a customer to Premium tier if eligible.
	 * @param customerEmail Email of the customer to upgrade
	 * @return true if upgrade was successful, false otherwise
	 */
	public boolean upgradeCustomerToPremium(String customerEmail) {

		String loadResult = ReadCustomer();
		if (!loadResult.contains("successfully")) {
			System.err.println("Error loading customers:" + loadResult);
			return false;
		}

		for (int i = 0; i < _customers.size(); i++) {
			Customers customer = _customers.get(i);

			if (customer.get_customerEmail().equalsIgnoreCase(customerEmail)) {

				if (customer instanceof PremiumCustomer) {
					return false;
				}

				// Create new Premium customer
				PremiumCustomer upgraded = new PremiumCustomer(
						customer.get_customerName(),
						customer.get_customerEmail(),
						customer.get_customerPassword()
						);

				upgraded.set_customerCredits(customer.get_customerCredits());
				upgraded._commentsCounter = customer.get_commentsCounter();

				_customers.set(i, upgraded);

				if (SaveCustomer().contains("successfully")) {
					return true;
				} else {
					return false;
				}
			}
		}

		return false;
	}

	/**
	 * Authenticates a customer's login credentials.
	 * @param _customerEmail Customer's email
	 * @param _customerPassword Customer's password
	 * @return The authenticated customer object
	 * @throws MovieRentalExceptions If authentication fails
	 */
	public Customers logIn(String _customerEmail, String _customerPassword) throws MovieRentalExceptions {
		ReadCustomer();
		if (!(isValidEmail(_customerEmail))) {
			throw new MovieRentalExceptions("This email address needs to match the correct format.");
		}
		for (Customers c : _customers) {
			if (c.get_customerEmail().equals(_customerEmail)) {
				if (!(c.get_customerPassword().equals(_customerPassword))) {
					throw new MovieRentalExceptions("Incorrect password.");
				}
				//customerType(c);
				return c;
			}
		}
		throw new MovieRentalExceptions("This email address does not exist.");

	}

	/**
	 * Loads customer data from file.
	 */
	@SuppressWarnings("unchecked")
	public String ReadCustomer() {
		try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(_filepath))) {
			_customers = (ArrayList<Customers>) in.readObject();
			return "Data successfully loaded. ";
		} catch (IOException e) {
			return "Error reading the customer file: " + e.getMessage();
		} catch (ClassNotFoundException e) {
			return "Class definition not found while reading customer data.";
		}
	}

	/**
	 * Deletes a customer account.
	 * @param _customerEmail Email of the customer to delete
	 * @return Success message
	 */
	public String DeleteCustomer(String _customerEmail) {
		for (Customers c : _customers) {
			if (c.get_customerEmail().equals(_customerEmail)) {
				_customers.remove(c);
				break;
			}
			SaveCustomer();
		}
		return "The account was successfully deleted";
	}

	/**
	 * Returns the singleton instance of CustomerList.
	 */
	public static CustomerList getInstance() {
		if (_instance == null) {
			_instance = new CustomerList();
		}
		return _instance;
	}

	/**
	 * Returns the subscription plan name for a customer.
	 * @param customer The customer to check
	 * @return The plan name as String
	 */
	public String getCustomerPlan(Customers customer) {
		if (customer instanceof BasicCustomer) {
			return "Basic plan";
		} else if (customer instanceof MediumCustomer) {
			return "Medium plan";
		} else {
			return "Premium plan";
		}
	}
}

