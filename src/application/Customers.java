package application;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Abstract base class representing a customer with common properties and methods.
 */
public abstract class Customers implements Serializable {
	// Field variables
	private static final long serialVersionUID = 1L;
	protected String _customerName;
	protected String _customerEmail;
	protected String _customerPassword;
	protected int _commentsCounter;
	protected ArrayList< MovieRental> _customerMoviesRental;
	protected int _customerCredits;
	protected int _customerPrice;
	protected String _customerType;


	// Parameterized constructor
	public Customers(String customerName, String customerEmail, String customerPassword) {
		this._customerName = customerName;
		this._customerEmail = customerEmail;
		this._customerPassword = customerPassword;
		this._commentsCounter = 1;
		this._customerCredits = 200;
		this._customerMoviesRental = new ArrayList<>();
	}
	
	//Getters and setters
	public String get_customerName() {
		return _customerName;
	}
	

	public void set_customerName(String customerName) {
		this._customerName = customerName;
	}

	public String get_customerEmail() {
		return _customerEmail;
	}

	public void set_customerEmail(String customerEmail) {
		this._customerEmail = customerEmail;
	}

	public String get_customerPassword() {
		return _customerPassword;
	}

	public void set_customerPassword(String customerPassword) {
		this._customerPassword = customerPassword;
	}
	
	
	public int get_commentsCounter() {
		return _commentsCounter;
	}

	public void set_commentsCounter(int commentsCounter) {
		this._commentsCounter = commentsCounter;
	}

	public ArrayList<MovieRental> get_customerMovies() {
		return _customerMoviesRental;
	}

	public void set_customerMovies(ArrayList<MovieRental> customerMoviesRental) {
		this._customerMoviesRental = customerMoviesRental;
	}

	public int get_customerCredits() {
		return _customerCredits;
	}

	public int get_priceCredits() {
		return _customerPrice;
	}
	
	public void set_customerCredits(int customerCredits) {
		this._customerCredits = customerCredits;
	}

	/**
     * Deducts the rental price from customer's credits.
     */
	public void paymentRental(){
		this._customerCredits = this._customerCredits - this._customerPrice;
	}
	
	/**
     * Increments the customer's comment counter.
     */
	public void incrementCommentsCounter() {
        this._commentsCounter++;
    }

}
