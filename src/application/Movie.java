package application;

import java.util.ArrayList;

/**
 * Represents a movie with its properties and associated comments.
 */
public class Movie {
	//Field variables
	private final int _movieID;
	private final String _movieTitle;
	private final String _movieAuthor;
	private final String _yearOfRelease;
	private String _movieSinopsis;
	private ArrayList<String> _movieComments = new ArrayList<>();

	//Parameterized constructor
	public Movie(int movieID, String movieTitle, String movieAuthor, String yearOfRelease, String movieSinopsis) {
		this._movieID = movieID;
		this._movieTitle = movieTitle;
		this._movieAuthor = movieAuthor;
		this._yearOfRelease = yearOfRelease;
		this._movieSinopsis = movieSinopsis;
	}

	//Getters and setters
	public String get_movieSinopsis() {
		return _movieSinopsis;
	}

	public void set_movieSinopsis(String movieSinopsis) {
		this._movieSinopsis = movieSinopsis;
	}

	public ArrayList<String> get_movieComments() {
		return _movieComments;
	}

	public void set_movieComments(ArrayList<String> movieComments) {
		this._movieComments = movieComments;
	}

	public int get_movieID() {
		return _movieID;
	}

	public String get_movieTitle() {
		return _movieTitle;
	}

	public String get_movieAuthor() {
		return _movieAuthor;
	}

	public String get_yearOfRelease() {
		return _yearOfRelease;
	}

}

