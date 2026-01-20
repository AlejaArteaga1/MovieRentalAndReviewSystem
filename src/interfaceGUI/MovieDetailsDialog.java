package interfaceGUI;

import application.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Dialog for displaying detailed movie information and rental management.
 */
public class MovieDetailsDialog extends JDialog {
	private Movie movie;

	/**
	 * Creates a new movie details dialog.
	 * @param parent The parent frame
	 * @param movie The movie to display
	 */
	public MovieDetailsDialog(JFrame parent, Movie movie) {
		super(parent, "Movie Details", true);
		this.movie = movie;
		setSize(600, 500);
		setLocationRelativeTo(parent);

		JPanel panel = new JPanel(new BorderLayout());
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Movie info
		JPanel infoPanel = new JPanel();
		infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

		JLabel titleLabel = new JLabel(movie.get_movieTitle() + " (" + movie.get_yearOfRelease() + ")");
		titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
		infoPanel.add(titleLabel);

		infoPanel.add(new JLabel("Director: " + movie.get_movieAuthor()));
		/*infoPanel.add(new JLabel("Rental End Date: " + movie.getRentalEndDate()));*/

		JTextArea synopsisArea = new JTextArea("Synopsis: " + movie.get_movieSinopsis());
		synopsisArea.setLineWrap(true);
		synopsisArea.setWrapStyleWord(true);
		synopsisArea.setEditable(false);
		synopsisArea.setBackground(panel.getBackground());
		infoPanel.add(synopsisArea);

		panel.add(infoPanel, BorderLayout.NORTH);

		// Rental management
		JPanel rentalPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

		JButton extendButton = new JButton("Extend Rental");
		extendButton.addActionListener(e -> extendRental());

		JButton returnButton = new JButton("Return Movie");
		returnButton.addActionListener(e -> returnMovie());

		rentalPanel.add(extendButton);
		rentalPanel.add(returnButton);

		panel.add(rentalPanel, BorderLayout.CENTER);

		// Comments section
		JTabbedPane tabbedPane = new JTabbedPane();

		// Comments tab
		JPanel commentsPanel = new JPanel(new BorderLayout());

		DefaultListModel<String> commentsModel = new DefaultListModel<>();
		commentsModel.addElement("John: Great movie! Highly recommend.");
		commentsModel.addElement("Sarah: The cinematography is amazing.");

		JList<String> commentsList = new JList<>(commentsModel);
		commentsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		JScrollPane commentsScroll = new JScrollPane(commentsList);
		commentsPanel.add(commentsScroll, BorderLayout.CENTER);

		// Add comment section
		JPanel addCommentPanel = new JPanel(new BorderLayout());
		JTextField newCommentField = new JTextField();
		JButton addCommentButton = new JButton("Add Comment");
		addCommentButton.addActionListener(e -> {
			if (!newCommentField.getText().isEmpty()) {
				commentsModel.addElement("You: " + newCommentField.getText());
				newCommentField.setText("");
			}
		});

		addCommentPanel.add(newCommentField, BorderLayout.CENTER);
		addCommentPanel.add(addCommentButton, BorderLayout.EAST);
		commentsPanel.add(addCommentPanel, BorderLayout.SOUTH);

		tabbedPane.addTab("Comments", commentsPanel);

		// Reviews tab (similar to comments but with ratings)
		JPanel reviewsPanel = new JPanel(new BorderLayout());
		reviewsPanel.add(new JLabel("Movie reviews would go here"), BorderLayout.CENTER);
		tabbedPane.addTab("Reviews", reviewsPanel);

		panel.add(tabbedPane, BorderLayout.SOUTH);

		add(panel);
	}

	/**
	 * Extends the rental period for the current movie.
	 */
	private void extendRental() {
		JOptionPane.showMessageDialog(this, "Rental extended for " + movie.get_movieTitle());
		dispose();
	}

	/**
	 * Returns the currently rented movie.
	 */
	private void returnMovie() {
		int confirm = JOptionPane.showConfirmDialog(this, 
				"Are you sure you want to return " + movie.get_movieTitle() + "?", 
				"Confirm Return", JOptionPane.YES_NO_OPTION);

		if (confirm == JOptionPane.YES_OPTION) {
			JOptionPane.showMessageDialog(this, movie.get_movieTitle()+ " has been returned");
			dispose();
		}
	}
}



