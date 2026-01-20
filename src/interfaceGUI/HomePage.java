package interfaceGUI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import application.Comments;
import application.CommentsList;
import application.CustomerList;
import application.Customers;
import application.Movie;
import application.MovieApi;
import application.MovieRental;
import application.MovieRentalExceptions;
import application.MovieRentalList;

/**
 * The main home page for the Movie Rental application after user login.
 */
public class HomePage extends JFrame {
	//Field variables
	private Customers customer;
	private MovieRentalList movieRentalList = MovieRentalList.getInstance();
	private JTextField searchField;
	private JPanel searchResultsPanel;
	private JPanel centerPanel = new JPanel(new BorderLayout());
	private CustomerList customerList = CustomerList.getInstance();

	/**
	 * Creates a new HomePage for the specified customer.
	 * @param customer The logged-in customer
	 */
	public HomePage(Customers customer) {
		this.customer = customer;
		setTitle("Movie Rental - Home");
		setSize(1000, 700);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		// Main layout with BorderLayout
		setLayout(new BorderLayout());

		// Top panel with app name and navigation
		add(createTopPanel(), BorderLayout.NORTH);

		// Center panel with rented movies
		add(createCenterPanel(), BorderLayout.CENTER);

		// Right panel with profile info
		add(createRightPanel(), BorderLayout.EAST);
	}

	/**
	 * Creates the top panel with app title, search bar, and navigation buttons.
	 * @return The configured top panel
	 */
	private JPanel createTopPanel() {
		JPanel topPanel = new JPanel(new BorderLayout());
		topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		topPanel.setBackground(new Color(240, 240, 240));

		// App title
		JLabel titleLabel = new JLabel("Movie Rental App", SwingConstants.CENTER);
		titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
		topPanel.add(titleLabel, BorderLayout.CENTER);

		// Search bar
		JPanel searchPanel = new JPanel(new BorderLayout());
		searchField = new JTextField();
		searchField.setPreferredSize(new Dimension(300, 30));
		JButton searchButton = new JButton("Search");
		searchButton.addActionListener(e -> searchMovies());

		searchPanel.add(searchField, BorderLayout.CENTER);
		searchPanel.add(searchButton, BorderLayout.EAST);
		topPanel.add(searchPanel, BorderLayout.NORTH);

		// Navigation bar
		JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));

		JButton reservationButton = new JButton("My Reservations");
		reservationButton.addActionListener(e -> browseMovies());

		JButton homeButton = new JButton("Home");
		homeButton.addActionListener(e -> refreshHomePage());

		navPanel.add(homeButton);
		navPanel.add(reservationButton);

		topPanel.add(navPanel, BorderLayout.SOUTH);

		return topPanel;
	}

	/**
	 * Searches for movies based on the search field input.
	 */
	private void searchMovies() {
		String query = searchField.getText().trim();
		if (query.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Please enter a movie title to search");
			return;
		}

		try {
			centerPanel.removeAll();
			searchResultsPanel = new JPanel();
			searchResultsPanel.setLayout(new BoxLayout(searchResultsPanel, BoxLayout.Y_AXIS));

			Movie searchedMovie = MovieApi.get_movieDetails(query);
			CommentsList commentsList = CommentsList.getInstance();
			commentsList.loadComments(); 

			if (searchedMovie != null) {
				// Main panel for the movie and comments
				JPanel movieContainer = new JPanel();
				movieContainer.setLayout(new BoxLayout(movieContainer, BoxLayout.Y_AXIS));
				movieContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

				JPanel movieCard = createMovieCard(searchedMovie);
				movieContainer.add(movieCard);

				// Comments panel with scroll
				JPanel commentsContainer = new JPanel(new BorderLayout());
				commentsContainer.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

				JLabel commentsTitle = new JLabel("User Comments");
				commentsTitle.setFont(new Font("Arial", Font.BOLD, 14));
				commentsContainer.add(commentsTitle, BorderLayout.NORTH);

				JPanel commentsPanel = new JPanel();
				commentsPanel.setLayout(new BoxLayout(commentsPanel, BoxLayout.Y_AXIS));

				List<Comments> movieComments = commentsList.getCommentsForMovie(searchedMovie.get_movieTitle());
				if (movieComments.isEmpty()) {
					JLabel noComments = new JLabel("No comments yet for this movie.");
					noComments.setFont(new Font("Arial", Font.ITALIC, 12));
					commentsPanel.add(noComments);
				} else {
					for (Comments comment : movieComments) {
						JPanel commentPanel = createCommentPanel(comment);
						commentsPanel.add(commentPanel);
						commentsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
					}
				}

				JScrollPane commentsScroll = new JScrollPane(commentsPanel);
				commentsScroll.setPreferredSize(new Dimension(600, 200));
				commentsContainer.add(commentsScroll, BorderLayout.CENTER);

				movieContainer.add(commentsContainer);

				// Reserve button
				JButton reserveButton = new JButton("Reserve This Movie");
				reserveButton.addActionListener(e -> showReservationDialog(searchedMovie));
				reserveButton.setAlignmentX(Component.CENTER_ALIGNMENT);
				movieContainer.add(Box.createRigidArea(new Dimension(0, 10)));
				movieContainer.add(reserveButton);

				searchResultsPanel.add(movieContainer);
			} else {
				searchResultsPanel.add(new JLabel("Movie not found!"));
			}

			centerPanel.add(new JScrollPane(searchResultsPanel), BorderLayout.CENTER);
			centerPanel.revalidate();
			centerPanel.repaint();
		} catch (IOException ex) {
			JOptionPane.showMessageDialog(this, "Error searching for movies: " + ex.getMessage());
			ex.printStackTrace();
		}
	}

	/**
	 * Creates a panel to display a single comment.
	 * @param comment The comment to display
	 * @return The configured comment panel
	 */
	private JPanel createCommentPanel(Comments comment) {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(220, 220, 220)),
				BorderFactory.createEmptyBorder(8, 8, 8, 8)
				));
		panel.setBackground(new Color(245, 245, 245));

		JLabel userLabel = new JLabel(comment.getCustomerName() + ":");
		userLabel.setFont(new Font("Arial", Font.BOLD, 12));
		userLabel.setForeground(new Color(70, 70, 70));

		JTextArea commentText = new JTextArea(comment.getComment());
		commentText.setEditable(false);
		commentText.setLineWrap(true);
		commentText.setWrapStyleWord(true);
		commentText.setBackground(new Color(245, 245, 245));
		commentText.setBorder(BorderFactory.createEmptyBorder(5, 5, 0, 0));

		panel.add(userLabel, BorderLayout.NORTH);
		panel.add(commentText, BorderLayout.CENTER);

		return panel;
	}

	/**
	 * Shows the reservation dialog for the specified movie.
	 * @param movie The movie to reserve
	 */
	private void showReservationDialog(Movie movie) {
		ReservationDialog reservationDialog = new ReservationDialog(this, movie, customer);
		reservationDialog.setVisible(true);
	}

	/**
	 * Creates the right panel with profile actions.
	 * @return The configured right panel
	 */
	private JPanel createRightPanel() {
		JPanel rightPanel = new JPanel();
		rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
		rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		rightPanel.setPreferredSize(new Dimension(250, getHeight()));

		// Buttons
		JButton settingsButton = new JButton("Settings");
		settingsButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		settingsButton.addActionListener(e -> openSettings());
		rightPanel.add(settingsButton);

		rightPanel.add(Box.createRigidArea(new Dimension(0, 10)));

		JButton logoutButton = new JButton("Log Out");
		logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		logoutButton.addActionListener(e -> logout());
		rightPanel.add(logoutButton);

		return rightPanel;
	}

	/**
	 * Creates a card panel to display movie information.
	 * @param movie The movie to display
	 * @return The configured movie card panel
	 */
	private JPanel createMovieCard(Movie movie) {
		JPanel cardPanel = new JPanel(new BorderLayout(10, 10));
		cardPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY),
				BorderFactory.createEmptyBorder(10, 10, 10, 10)));



		// Movie details
		JPanel detailsPanel = new JPanel();
		detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));

		JLabel titleLabel = new JLabel(movie.get_movieTitle());
		titleLabel.setFont(new Font("Arial", Font.BOLD, 16));

		JLabel yearLabel = new JLabel("Year: " + movie.get_yearOfRelease());
		JLabel directorLabel = new JLabel("Director: " + movie.get_movieAuthor());

		JTextArea synopsisArea = new JTextArea(movie.get_movieSinopsis());
		synopsisArea.setLineWrap(true);
		synopsisArea.setWrapStyleWord(true);
		synopsisArea.setEditable(false);
		synopsisArea.setBackground(cardPanel.getBackground());

		detailsPanel.add(titleLabel);
		detailsPanel.add(yearLabel);
		detailsPanel.add(directorLabel);
		detailsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
		detailsPanel.add(new JLabel("Synopsis:"));
		detailsPanel.add(new JScrollPane(synopsisArea));

		cardPanel.add(detailsPanel, BorderLayout.CENTER);
		return cardPanel;
	}

	/**
	 * Creates the center panel with featured movies.
	 * @return The configured center panel
	 */
	private JPanel createCenterPanel() {
		centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		JLabel rentedLabel = new JLabel("Featured Movies");
		rentedLabel.setFont(new Font("Arial", Font.BOLD, 18));
		centerPanel.add(rentedLabel, BorderLayout.NORTH);

		// Panel for featured movies
		JPanel featuredMoviesPanel = new JPanel();
		featuredMoviesPanel.setLayout(new BoxLayout(featuredMoviesPanel, BoxLayout.Y_AXIS));

		try {
			// Get default movies from API
			List<Movie> defaultMovies = MovieApi.getDefaultMovies();

			// Add each movie to the panel
			for (Movie movie : defaultMovies) {
				featuredMoviesPanel.add(createMovieCard(movie));
				featuredMoviesPanel.add(Box.createRigidArea(new Dimension(0, 10)));
			}
		} catch (IOException e) {
			featuredMoviesPanel.add(new JLabel("Error loading featured movies"));
			e.printStackTrace();
		}

		JScrollPane scrollPane = new JScrollPane(featuredMoviesPanel);
		centerPanel.add(scrollPane, BorderLayout.CENTER);

		return centerPanel;
	}

	/**
	 * Refreshes the home page to show featured movies.
	 */
	private void refreshHomePage() {
		// Clear the center panel
		centerPanel.removeAll();

		// Add the featured movies label
		JLabel rentedLabel = new JLabel("Featured Movies");
		rentedLabel.setFont(new Font("Arial", Font.BOLD, 18));
		centerPanel.add(rentedLabel, BorderLayout.NORTH);

		// Panel for featured movies
		JPanel featuredMoviesPanel = new JPanel();
		featuredMoviesPanel.setLayout(new BoxLayout(featuredMoviesPanel, BoxLayout.Y_AXIS));

		try {
			// Get default movies from API
			List<Movie> defaultMovies = MovieApi.getDefaultMovies();

			// Add each movie to the panel
			for (Movie movie : defaultMovies) {
				featuredMoviesPanel.add(createMovieCard(movie));
				featuredMoviesPanel.add(Box.createRigidArea(new Dimension(0, 10)));
			}
		} catch (IOException e) {
			featuredMoviesPanel.add(new JLabel("Error loading featured movies"));
			e.printStackTrace();
		}

		JScrollPane scrollPane = new JScrollPane(featuredMoviesPanel);
		centerPanel.add(scrollPane, BorderLayout.CENTER);

		// Refresh the UI
		centerPanel.revalidate();
		centerPanel.repaint();
	}

	/**
	 * Shows the user's rented movies and allows management.
	 */
	private void browseMovies() {
		centerPanel.removeAll();
		JLabel rentedLabel = new JLabel("My Rented Movies");
		rentedLabel.setFont(new Font("Arial", Font.BOLD, 18));
		centerPanel.add(rentedLabel, BorderLayout.NORTH);

		JPanel rentedMoviesPanel = new JPanel();
		rentedMoviesPanel.setLayout(new BoxLayout(rentedMoviesPanel, BoxLayout.Y_AXIS));

		try {
			ArrayList<MovieRental> rentedMovies = getRentedMoviesForUser(customer.get_customerEmail());
			CommentsList commentsList = CommentsList.getInstance();

			if (rentedMovies.isEmpty()) {
				rentedMoviesPanel.add(new JLabel("You haven't rented any movies yet."));
			} else {
				for (MovieRental rental : rentedMovies) {
					JPanel rentalPanel = new JPanel();
					rentalPanel.setLayout(new BoxLayout(rentalPanel, BoxLayout.Y_AXIS));
					rentalPanel.setBorder(BorderFactory.createCompoundBorder(
							BorderFactory.createLineBorder(Color.LIGHT_GRAY),
							BorderFactory.createEmptyBorder(10, 10, 10, 10)));

					// Movie info
					JLabel movieTitleLabel = new JLabel("Movie: " + rental.get_movieTitle());
					movieTitleLabel.setFont(new Font("Arial", Font.BOLD, 14));
					rentalPanel.add(movieTitleLabel);
					rentalPanel.add(new JLabel("From: " + rental.get_start_date() + " to " + rental.get_end_date()));

					// Existing comments section
					List<Comments> userComments = commentsList.getUserCommentsForMovie(
							customer.get_customerName(), 
							rental.get_movieTitle()
							);

					if (!userComments.isEmpty()) {
						rentalPanel.add(new JLabel("Your Previous Comments:"));
						for (Comments comment : userComments) {
							JTextArea commentArea = new JTextArea(comment.getComment());
							commentArea.setEditable(false);
							commentArea.setLineWrap(true);
							commentArea.setWrapStyleWord(true);
							commentArea.setBackground(rentalPanel.getBackground());
							rentalPanel.add(commentArea);
						}
					}

					// New comment section
					rentalPanel.add(new JLabel("Add New Comment:"));
					JTextArea newCommentArea = new JTextArea(3, 20);
					newCommentArea.setLineWrap(true);
					newCommentArea.setWrapStyleWord(true);
					JScrollPane commentScroll = new JScrollPane(newCommentArea);
					rentalPanel.add(commentScroll);

					// Save comment button
					JButton saveCommentButton = new JButton("Post Comment");
					saveCommentButton.addActionListener(e -> {
						String commentText = newCommentArea.getText().trim();
						if (!commentText.isEmpty()) {
							commentsList.addComment(customer.get_customerName(), rental.get_movieTitle(),commentText);
							customer.incrementCommentsCounter();
							customerList.SaveCustomer();
							customerList.customerType(customer);
							JOptionPane.showMessageDialog(this, "Comment posted successfully!");
							browseMovies(); // Refresh the view
						}
					});
					rentalPanel.add(saveCommentButton);

					// Edit and Delete buttons
					JPanel buttonPanel = new JPanel(new FlowLayout());
					JButton editButton = new JButton("Edit Reservation");
					editButton.addActionListener(e -> showEditReservationDialog(rental.get_rentalId(), this));
					buttonPanel.add(editButton);

					JButton deleteButton = new JButton("Delete Reservation");
					deleteButton.addActionListener(e -> deleteReservation(rental.get_rentalId()));
					buttonPanel.add(deleteButton);

					rentalPanel.add(buttonPanel);
					rentedMoviesPanel.add(rentalPanel);
					rentedMoviesPanel.add(Box.createRigidArea(new Dimension(0, 10)));
				}
			}

			JScrollPane scrollPane = new JScrollPane(rentedMoviesPanel);
			centerPanel.add(scrollPane, BorderLayout.CENTER);
			centerPanel.revalidate();
			centerPanel.repaint();
		} catch (Exception e) {
			rentedMoviesPanel.add(new JLabel("Error loading rented movies"));
			e.printStackTrace();
		}
	}

	/**
	 * Shows the edit reservation dialog for the specified rental.
	 * @param rentalId The ID of the rental to edit
	 * @param parentComponent The parent component for the dialog
	 */
	public void showEditReservationDialog(String rentalId, Component parentComponent) {
		MovieRental rental = movieRentalList.findRentalById(rentalId);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

		if (rental == null) {
			JOptionPane.showMessageDialog(parentComponent,
					"Rental not found!",
					"Error",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		JPanel panel = new JPanel(new GridLayout(0, 1));

		// Show booking information
		panel.add(new JLabel("Editing rental ID: " + rental.get_rentalId()));
		panel.add(new JLabel("Movie: " + rental.get_movieTitle()));
		panel.add(new JLabel("Current end date: " + rental.get_end_date().format(formatter)));

		// Field for new date
		panel.add(new JLabel("New end date (yyyy-MM-dd):"));
		JTextField endDateField = new JTextField(rental.get_end_date().format(formatter));
		panel.add(endDateField);

		int result = JOptionPane.showConfirmDialog(
				parentComponent,
				panel,
				"Edit Reservation End Date",
				JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE);

		if (result == JOptionPane.OK_OPTION) {
			try {
				LocalDate newEndDate = LocalDate.parse(endDateField.getText(), formatter);
				LocalDate today = LocalDate.now();

				if (newEndDate.isAfter(today)) {
					movieRentalList.updateRentalEndDate(rentalId, newEndDate);
					JOptionPane.showMessageDialog(parentComponent,
							"End date updated successfully!",
							"Success",
							JOptionPane.INFORMATION_MESSAGE);
				} else {
					JOptionPane.showMessageDialog(parentComponent,
							"The end date must be after today",
							"Error",
							JOptionPane.ERROR_MESSAGE);
				}
				browseMovies();
			} catch (DateTimeParseException e) {
				JOptionPane.showMessageDialog(parentComponent,
						"Invalid date format. Use yyyy-MM-dd format (e.g. 2025-04-20).",
						"Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	/**
	 * Deletes the specified reservation after confirmation.
	 * @param rentalId The ID of the rental to delete
	 */
	private void deleteReservation(String rentalId) {
		int confirm = JOptionPane.showConfirmDialog(this,
				"Are you sure you want to delete this reservation?",
				"Confirm Deletion",
				JOptionPane.YES_NO_OPTION);

		if (confirm == JOptionPane.YES_OPTION) {
			movieRentalList.DeleteRental(rentalId);
			browseMovies();
		}
	}

	/**
	 * Gets all rented movies for the specified user.
	 * @param userEmail The email of the user
	 * @return List of rented movies
	 */
	private ArrayList<MovieRental> getRentedMoviesForUser(String userEmail) {
		ArrayList<MovieRental> rentedMovies = new ArrayList<>();
		try {
			rentedMovies = MovieRentalList.getInstance().getRentedMovies(userEmail);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return rentedMovies;
	}

	/**
	 * Opens the settings dialog.
	 */
	private void openSettings() {
		SettingsDialog settingsDialog = new SettingsDialog(this, customer);
		settingsDialog.setVisible(true);
		customerList.customerType(customer);
		System.out.println(customer.get_commentsCounter());	
	}
	/**
	 * Logs out the current user and returns to login screen.
	 */
	public void logout() {
		LoginAndRegistrationForm loginScreen = new LoginAndRegistrationForm();
		loginScreen.setVisible(true);
		this.dispose();
	}

}

/**
 * Dialog for making movie reservations.
 */
class ReservationDialog extends JDialog {
	private MovieRentalList movieRentalList = MovieRentalList.getInstance();

	//Parameterized constructor
	public ReservationDialog(JFrame parent, Movie movie, Customers customer) {
		super(parent, "Reserve " + movie.get_movieTitle(), true);
		setSize(400, 300);
		setLocationRelativeTo(parent);

		JPanel panel = new JPanel(new BorderLayout(10, 10));
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Movie info
		JLabel titleLabel = new JLabel("Reserving: " + movie.get_movieTitle());
		titleLabel.setFont(new Font("Arial", Font.BOLD, 16));

		// Reservation form
		JPanel formPanel = new JPanel(new GridLayout(4, 2, 5, 5));
		formPanel.add(new JLabel("Start Date: Your reservation starts today"));

		formPanel.add(new JLabel("End Date:"));
		JTextField endDateField = new JTextField();
		formPanel.add(endDateField);

		formPanel.add(new JLabel("Value: " + customer.get_priceCredits()));

		// Buttons
		JButton confirmButton = new JButton("Confirm Reservation");
		confirmButton.addActionListener(e -> {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
			String endDateText = endDateField.getText().trim();
			try {
				LocalDate endDate = LocalDate.parse(endDateText, formatter);
				LocalDate today = LocalDate.now();

				if (endDate.isAfter(today)) {
					try {
						movieRentalList.createRental(customer, movie.get_movieTitle(), endDate);
					} catch (MovieRentalExceptions ex) {
						JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);

					}
					JOptionPane.showMessageDialog(this, "Reservation confirmed for " + movie.get_movieTitle());
					dispose();
				} else {
					JOptionPane.showMessageDialog(this, "The end date must be after today");
				}

			} catch (DateTimeParseException t) {
				JOptionPane.showMessageDialog(this, "Invalid date format. Use yyyy-MM-dd format (e.g. 2025-04-20).");
			}

		});

		JButton cancelButton = new JButton("Cancel");
		cancelButton.addActionListener(e -> dispose());

		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		buttonPanel.add(cancelButton);
		buttonPanel.add(confirmButton);

		panel.add(titleLabel, BorderLayout.NORTH);
		panel.add(formPanel, BorderLayout.CENTER);
		panel.add(buttonPanel, BorderLayout.SOUTH);

		add(panel);
	}
}


