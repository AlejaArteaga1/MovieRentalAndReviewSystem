package application;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Represents a movie rental transaction with customer and movie details.
 */
public class MovieRental implements Serializable{
	// Field variables
	private String _rentalId;
	private String _customerName;
	private String _customerEmail;
	private String _movieTitle;
	private LocalDate _start_date;
	private LocalDate _end_date;

	
	//Parameterized constructor
	public MovieRental(String _customerName, String _customerEmail, String _movieTitle,
			LocalDate _end_date) {
		super();
		this._rentalId = (generateUUID());
		this._customerName = _customerName;
		this._customerEmail = _customerEmail;
		this._movieTitle = _movieTitle;
		this._start_date = LocalDate.now();
		this._end_date = _end_date;

	}
	
	//Getters and setters
	public LocalDate get_end_date() {
		return _end_date;
	}
	
	public void set_end_date(LocalDate _end_date) {
		this._end_date = _end_date;
	}
	public String get_customerName() {
		return _customerName;
	}
	public String get_customerEmail() {
		return _customerEmail;
	}
	public String get_movieTitle() {
		return _movieTitle;
	}
	public LocalDate get_start_date() {
		return _start_date;
	}
	
	/**
     * Generates a unique identifier for the rental.
     * @return Generated UUID as String
     */
	public static String generateUUID() {
	    return UUID.randomUUID().toString();
	}

	public String get_rentalId() {
		return _rentalId;
	}

}
