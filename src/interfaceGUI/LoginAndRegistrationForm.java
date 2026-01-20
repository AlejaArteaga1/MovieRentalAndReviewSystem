package interfaceGUI;

import javax.swing.*;
import application.*;
import java.awt.*;
import java.awt.event.*;

/**
 * The login and registration form for the Movie Rental application.
 */
public class LoginAndRegistrationForm extends JFrame {
	//Field variables
	private JPanel cardPanel;
	private CardLayout cardLayout;
	private CustomerList customerList = CustomerList.getInstance();
	private Customers customer;

	// Login components
	private JTextField loginEmailField;
	private JPasswordField loginPasswordField;

	// Register components
	private JTextField regNameField, regEmailField;
	private JPasswordField regPasswordField, regConfirmPasswordField;

	/**
	 * Creates a new authentication form.
	 */
	public LoginAndRegistrationForm() {
		setTitle("Movie Rental - Authentication");
		setSize(450, 400);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		// Create card layout panel
		cardLayout = new CardLayout();
		cardPanel = new JPanel(cardLayout);

		// Create the login panel
		cardPanel.add(createLoginPanel(), "login");

		// Create the registration panel
		cardPanel.add(createRegistrationPanel(), "register");

		// Show login panel first
		cardLayout.show(cardPanel, "login");

		add(cardPanel);
	}

	/**
	 * Creates the login panel.
	 * @return The configured login panel
	 */
	private JPanel createLoginPanel() {
		JPanel panel = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);

		// Title
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.gridwidth = 2;
		gbc.anchor = GridBagConstraints.CENTER;
		JLabel titleLabel = new JLabel("Movie Rental App");
		titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
		panel.add(titleLabel, gbc);

		// Email
		gbc.gridy++;
		gbc.gridwidth = 1;
		gbc.anchor = GridBagConstraints.LINE_END;
		panel.add(new JLabel("Email:"), gbc);

		gbc.gridx = 1;
		gbc.anchor = GridBagConstraints.LINE_START;
		loginEmailField = new JTextField(20);
		panel.add(loginEmailField, gbc);

		// Password
		gbc.gridx = 0;
		gbc.gridy++;
		gbc.anchor = GridBagConstraints.LINE_END;
		panel.add(new JLabel("Password:"), gbc);

		gbc.gridx = 1;
		gbc.anchor = GridBagConstraints.LINE_START;
		loginPasswordField = new JPasswordField(20);
		panel.add(loginPasswordField, gbc);

		// Login Button
		gbc.gridx = 0;
		gbc.gridy++;
		gbc.gridwidth = 2;
		gbc.anchor = GridBagConstraints.CENTER;
		JButton loginButton = new JButton("Login");
		loginButton.addActionListener(e -> attemptLogin());
		panel.add(loginButton, gbc);

		// Register Link
		gbc.gridy++;
		JLabel registerLabel = new JLabel("Don't have an account? Register here");
		registerLabel.setForeground(Color.BLUE);
		registerLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		registerLabel.addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {
				cardLayout.show(cardPanel, "register");
			}
		});
		panel.add(registerLabel, gbc);

		return panel;
	}

	/**
	 * Creates the registration panel.
	 * @return The configured registration panel
	 */
	private JPanel createRegistrationPanel() {
		JPanel panel = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);

		// Title
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.gridwidth = 2;
		gbc.anchor = GridBagConstraints.CENTER;
		JLabel titleLabel = new JLabel("Create New Account");
		titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
		panel.add(titleLabel, gbc);

		// Name
		gbc.gridy++;
		gbc.gridwidth = 1;
		gbc.anchor = GridBagConstraints.LINE_END;
		panel.add(new JLabel("Full Name:"), gbc);

		gbc.gridx = 1;
		gbc.anchor = GridBagConstraints.LINE_START;
		regNameField = new JTextField(20);
		panel.add(regNameField, gbc);

		// Email
		gbc.gridx = 0;
		gbc.gridy++;
		gbc.anchor = GridBagConstraints.LINE_END;
		panel.add(new JLabel("Email:"), gbc);

		gbc.gridx = 1;
		gbc.anchor = GridBagConstraints.LINE_START;
		regEmailField = new JTextField(20);
		panel.add(regEmailField, gbc);

		// Password
		gbc.gridx = 0;
		gbc.gridy++;
		gbc.anchor = GridBagConstraints.LINE_END;
		panel.add(new JLabel("Password:"), gbc);

		gbc.gridx = 1;
		gbc.anchor = GridBagConstraints.LINE_START;
		regPasswordField = new JPasswordField(20);
		panel.add(regPasswordField, gbc);

		// Confirm Password
		gbc.gridx = 0;
		gbc.gridy++;
		gbc.anchor = GridBagConstraints.LINE_END;
		panel.add(new JLabel("Confirm Password:"), gbc);

		gbc.gridx = 1;
		gbc.anchor = GridBagConstraints.LINE_START;
		regConfirmPasswordField = new JPasswordField(20);
		panel.add(regConfirmPasswordField, gbc);

		// Register Button
		gbc.gridx = 0;
		gbc.gridy++;
		gbc.gridwidth = 2;
		gbc.anchor = GridBagConstraints.CENTER;
		JButton registerButton = new JButton("Register");
		registerButton.addActionListener(e -> attemptRegistration());
		panel.add(registerButton, gbc);

		// Back to Login Link
		gbc.gridy++;
		JLabel loginLabel = new JLabel("Already have an account? Login here");
		loginLabel.setForeground(Color.BLUE);
		loginLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		loginLabel.addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {
				cardLayout.show(cardPanel, "login");
			}
		});
		panel.add(loginLabel, gbc);

		return panel;
	}

	/**
	 * Attempts to log in the user with provided credentials.
	 */
	private void attemptLogin() {
		String email = loginEmailField.getText();
		String password = new String(loginPasswordField.getPassword());
		isValidUser(email, password);
	}

	/**
	 * Attempts to register a new user with provided information.
	 */
	private void attemptRegistration() {
		String name = regNameField.getText();
		String email = regEmailField.getText();
		String password = new String(regPasswordField.getPassword());
		String confirmPassword = new String(regConfirmPasswordField.getPassword());

		if ((name.isEmpty() || email.isEmpty() || password.isEmpty()) || (!(password.equals(confirmPassword)))) {
			JOptionPane.showMessageDialog(this, "All fields are required and the passwords must match", "Registration Error", JOptionPane.ERROR_MESSAGE);
			return;
		}

		try {
			customerList.registrationForm(name, email, password); 
			// Here you would save the new user to your database
			JOptionPane.showMessageDialog(this, "Registration successful! Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
			cardLayout.show(cardPanel, "login");
			clearRegistrationFields();
		} catch(MovieRentalExceptions e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	/**
	 * Validates user credentials and logs them in if valid.
	 * @param email The user's email
	 * @param password The user's password
	 */
	private void isValidUser(String email, String password) {
		try {
			customer = customerList.logIn(email, password); 
			JOptionPane.showMessageDialog(this, "You are logged in to your account.", "Success", JOptionPane.INFORMATION_MESSAGE);
			openHomePage(customer);
		} catch(MovieRentalExceptions e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Log In Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	/**
	 * Opens the home page for the logged-in user.
	 * @param customer The authenticated customer
	 */
	private void openHomePage(Customers customer) {
		HomePage homePage = new HomePage(customer);
		homePage.setVisible(true);
		this.dispose();
	}

	/**
	 * Clears all registration form fields.
	 */
	private void clearRegistrationFields() {
		regNameField.setText("");
		regEmailField.setText("");
		regPasswordField.setText("");
		regConfirmPasswordField.setText("");
	}

}

