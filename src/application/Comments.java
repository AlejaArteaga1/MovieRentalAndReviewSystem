package application;

import java.io.Serializable;

/**
 * Represents a comment made by a customer about a movie.
 */
public class Comments implements Serializable {
	//Field variables
    private String _customerName;
    private String _movieTitle;
    private String _comment;
    
    //Parameterized constructor
    public Comments(String customerName, String movieTitle, String comment) {
        this._customerName = customerName;
        this._movieTitle = movieTitle;
        this._comment = comment;
    }
    
    //Getters
    public String getCustomerName() {
        return _customerName;
    }

    public String getMovieTitle() {
        return _movieTitle;
    }

    public String getComment() {
        return _comment;
    }
}
