package application;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages a list of comments with persistence functionality.
 * Implements the Singleton pattern to ensure only one instance exists.
 */
public class CommentsList {
	private ArrayList<Comments> comments;
	private static final String FILE_PATH = "MovieComments.ser";
	private static CommentsList instance;

	private CommentsList() {
		this.comments = new ArrayList<>();
		loadComments(); // Automatically loads on initialization
	}

	/**
	 * Returns the singleton instance of CommentsList.
	 * @return The single instance of CommentsList
	 */
	public static CommentsList getInstance() {
		if (instance == null) {
			instance = new CommentsList();
		}
		return instance;
	}

	/**
	 * Adds a new comment to the list and saves it.
	 * @param customerName Name of the customer making the comment
	 * @param movieTitle Title of the movie being commented on
	 * @param comment The comment text
	 */
	public void addComment(String customerName, String movieTitle, String comment) {
		comments.add(new Comments(customerName, movieTitle, comment));
		saveComments();
	}

	/**
	 * Retrieves all comments for a specific movie.
	 * @param movieTitle Title of the movie to get comments for
	 * @return List of comments for the specified movie
	 */
	public ArrayList<Comments> getCommentsForMovie(String movieTitle) {
		ArrayList<Comments> movieComments = new ArrayList<>();
		loadComments();
		for (Comments comment : comments) {
			if (comment.getMovieTitle().equalsIgnoreCase(movieTitle)) {
				movieComments.add(comment);
			}
		}
		return movieComments;
	}

	/**
	 * Retrieves comments made by a specific user for a specific movie.
	 * @param customerName Name of the customer
	 * @param movieTitle Title of the movie
	 * @return List of comments matching both customer and movie
	 */
	public ArrayList<Comments> getUserCommentsForMovie(String customerName, String movieTitle) {
		ArrayList<Comments> userComments = new ArrayList<>();
		loadComments();
		for (Comments comment : comments) {
			if (comment.getCustomerName().equals(customerName) && 
					comment.getMovieTitle().equalsIgnoreCase(movieTitle)) {
				userComments.add(comment);
			}
		}
		return userComments;
	}

	/**
	 * Saves the comments list to a file.
	 */
	private void saveComments() {
		try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_PATH))) {
			out.writeObject(comments);
		} catch (IOException e) {
			System.err.println("Error saving comments: " + e.getMessage());
			comments = new ArrayList<>();
		}
	}

	/**
	 * Loads comments from a file.
	 */
	@SuppressWarnings("unchecked")
	public ArrayList<Comments> loadComments() {
		File file = new File(FILE_PATH);
		if (!file.exists()) {
			comments = new ArrayList<Comments>();
		}

		try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_PATH))) {
			Object obj = in.readObject();
			if (obj instanceof ArrayList) {
				comments = (ArrayList<Comments>) obj;
			} else {
				comments = new ArrayList<>();
			}
		} catch (IOException | ClassNotFoundException e) {
			System.err.println("Error loading comments: " + e.getMessage());
			comments = new ArrayList<>();
		}
		return comments;
	}
}
