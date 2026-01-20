package application;

/**
 * Custom exception class for movie rental related errors.
 */
public class MovieRentalExceptions extends Exception{
	//Parameterized constructor
	public MovieRentalExceptions(String message) {
		super(message);
	}
	

}
