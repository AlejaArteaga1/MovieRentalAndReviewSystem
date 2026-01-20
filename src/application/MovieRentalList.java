package application;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Manages movie rental records with persistence functionality.
 * Implements the Singleton pattern.
 */
public class MovieRentalList {
	// Field variables
	private ArrayList<MovieRental> _movieRental;
	private static final String _filepath = "RentalRecords.ser";
	private static MovieRentalList _instance;
	private CustomerList customerList = CustomerList.getInstance();

	public MovieRentalList(){
		this._movieRental = new ArrayList<>();
	}

	/**
	 * Creates a new rental record if customer has sufficient credits.
	 * @param customer The renting customer
	 * @param _movieTitle Title of the movie to rent
	 * @param _end_date Planned return date
	 * @throws MovieRentalExceptions If customer has insufficient credits
	 */
	public void createRental(Customers customer, String _movieTitle, LocalDate _end_date) throws MovieRentalExceptions {
		if (customer.get_customerCredits() >= customer.get_priceCredits()){
			_movieRental.add(new MovieRental(customer.get_customerName(), customer.get_customerEmail(), _movieTitle, _end_date));
			customer.paymentRental();
			SaveRental();
			customerList.SaveCustomer();
		}
		else {
			throw new MovieRentalExceptions("You do not have enough credits to rent this movie");
		}

	}

	/**
	 * Updates the end date of an existing rental.
	 * @param rentalId ID of the rental to update
	 * @param newEndDate New end date for the rental
	 */
	public void updateRentalEndDate(String rentalId, LocalDate newEndDate) {
		MovieRental rental = findRentalById(rentalId);
		if (rental != null) {
			rental.set_end_date(newEndDate);
			SaveRental();
		}
	}

	/**
	 * Finds a rental by its unique ID.
	 * @param rentalId ID of the rental to find
	 * @return The found rental or null if not found
	 */
	public MovieRental findRentalById(String rentalId) {
		ReadRental();
		return _movieRental.stream()
				.filter(r -> r.get_rentalId().equals(rentalId))
				.findFirst()
				.orElse(null);
	}

	/**
	 * Saves the rental list to file.
	 */
	public String SaveRental() {
		try {
			ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(_filepath));
			out.writeObject(_movieRental);
			out.close();
		} catch (IOException e) {
			return "Error when saving to file";
		}
		return "Rental successfully added";
	}

	/**
	 * Loads rental data from file.
	 */
	@SuppressWarnings("unchecked")
	public String ReadRental() {
		try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(_filepath))) {
			_movieRental = (ArrayList<MovieRental>) in.readObject();
			return "Data successfully loaded. ";
		} catch (IOException e) {
			return "Error reading the rental information: " + e.getMessage();
		} catch (ClassNotFoundException e) {
			return "Class definition not found while reading rental data.";
		}
	}

	/**
	 * Deletes a rental record by its ID.
	 * @param rentalid ID of the rental to delete
	 * @return Success message
	 */
	public String DeleteRental(String rentalid) {
		ReadRental(); 

		MovieRental toRemove = null;
		for (MovieRental r : _movieRental) {
			if (r.get_rentalId().equals(rentalid)) {
				toRemove = r;
				break;
			}
		}

		if (toRemove != null) {
			_movieRental.remove(toRemove);
			SaveRental();  
			return "The rental was successfully deleted";
		} else {
			return "Rental not found";
		}
	}

	/**
	 * Retrieves all rentals for a specific customer.
	 * @param userEmail Email of the customer
	 * @return List of rentals for the customer
	 * @throws IOException If there's an error reading the data
	 */
	public ArrayList<MovieRental> getRentedMovies(String userEmail) throws IOException {
		ArrayList<MovieRental> rentedMovies = new ArrayList<>();
		ReadRental(); // Load the rentals from file, in case they have not been loaded yet.

		for (MovieRental rental : _movieRental) {
			if (rental.get_customerEmail().equalsIgnoreCase(userEmail)) {
				rentedMovies.add(rental); // Making sure to add MovieRental and not Movie
			}
		}

		return rentedMovies;
	}

	/**
	 * Returns the singleton instance of MovieRentalList.
	 */
	public static MovieRentalList getInstance() {
		if (_instance == null) {
			_instance = new MovieRentalList();
		}
		return _instance;
	}

}


