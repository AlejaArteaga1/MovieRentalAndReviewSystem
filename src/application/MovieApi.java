package application;

import okhttp3.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.json.*;

/**
 * Handles interactions with the MovieDB API to fetch movie information.
 */
public class MovieApi {
	//Field variables
	private static final String _apiKey = "2c2ad6222162febc72cddc5c45b2c92f";
	private static final String _apiLink = "https://api.themoviedb.org/3";
	private String _movieName;


	// Getters
	public String get_movieName() {
		return _movieName;
	}

	/**
     * Fetches detailed information about a movie from the API.
     * @param _movieName Name of the movie to search for
     * @return Movie object with details
     * @throws IOException If there's an error connecting to the API
     */
	public static Movie get_movieDetails(String _movieName) throws IOException {
		OkHttpClient client = new OkHttpClient();
		String searchUrl = _apiLink + "/search/movie?api_key=" + _apiKey + "&query=" + _movieName.replace(" ", "%20");

		// Request Object
		Request request = new Request.Builder().url(searchUrl).build();

		try (Response response = client.newCall(request).execute()) {
			if (!response.isSuccessful())
				throw new IOException("Error" + response);
			JSONObject jsonResponse = new JSONObject(response.body().string());
			JSONArray results = jsonResponse.getJSONArray("results");
			if (results.length() == 0) {
				System.out.println("No data found for the movie");
				return null;
			}
			JSONObject movie = results.getJSONObject(0);
			int movieId = movie.getInt("id");
			String title = movie.getString("title");
			String overview = movie.getString("overview");
			String releaseDate = movie.getString("release_date");

			// Get movie author
			String detailsUrl = _apiLink + "/movie/" + movieId + "?api_key=" + _apiKey + "&append_to_response=credits";
			request = new Request.Builder().url(detailsUrl).build();
			String director = "Unknown";

			try (Response detailsResponse = client.newCall(request).execute()) {
				if (!detailsResponse.isSuccessful())
					throw new IOException("Error: " + detailsResponse);

				JSONObject detailsJson = new JSONObject(detailsResponse.body().string());
				JSONArray crew = detailsJson.getJSONObject("credits").getJSONArray("crew");

				// Search for the movie director
				for (int i = 0; i < crew.length(); i++) {
					JSONObject person = crew.getJSONObject(i);
					if (person.getString("job").equals("Director")) {
						director = person.getString("name");
						break;
					}
				}
			}
			return new Movie(movieId, title, director, releaseDate, overview);
		}
	}
	
	/**
     * Retrieves a list of default popular movies.
     * @return List of default movies
     * @throws IOException If there's an error connecting to the API
     */
	public static ArrayList<Movie> getDefaultMovies() throws IOException {
	    ArrayList<Movie> defaultMovies = new ArrayList<>();
	    String[] movieTitles = {"Avengers: Endgame", "Titanic", "Encanto", "Beetlejuice", "Just Go with It"};

	    for (String title : movieTitles) {
	        defaultMovies.add(get_movieDetails(title));
	    }
	    return defaultMovies;
	}

	
}


