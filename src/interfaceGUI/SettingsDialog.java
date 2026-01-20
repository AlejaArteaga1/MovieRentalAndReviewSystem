package interfaceGUI;
import javax.swing.*;
import application.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Dialog for managing account settings.
 */
public class SettingsDialog extends JDialog {
	private JLabel nameField, emailField;
	private CustomerList customerList = CustomerList.getInstance();
	private Customers customer;

	/**
	 * Creates a new settings dialog.
	 * @param parent The parent frame
	 * @param customer The customer whose settings are being managed
	 */
	public SettingsDialog(JFrame parent, Customers customer) {
		super(parent, "Account Settings", true);
		this.customer = customer;
		setSize(500, 400);
		setLocationRelativeTo(parent);

		JPanel panel = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);

		// Title
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.gridwidth = 2;
		gbc.anchor = GridBagConstraints.CENTER;
		JLabel titleLabel = new JLabel("Account Settings");
		titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
		panel.add(titleLabel, gbc);

		// Name
		gbc.gridy++;
		gbc.gridwidth = 1;
		gbc.anchor = GridBagConstraints.LINE_END;
		panel.add(new JLabel("Name:"), gbc);

		gbc.gridx = 1;
		gbc.anchor = GridBagConstraints.LINE_START;
		nameField = new JLabel(customer.get_customerName());
		panel.add(nameField, gbc);

		// Email
		gbc.gridx = 0;
		gbc.gridy++;
		gbc.anchor = GridBagConstraints.LINE_END;
		panel.add(new JLabel("Email:"), gbc);

		gbc.gridx = 1;
		gbc.anchor = GridBagConstraints.LINE_START;
		emailField = new JLabel(customer.get_customerEmail());
		panel.add(emailField, gbc);

		// Credits Info
		gbc.gridx = 0;
		gbc.gridy++;
		gbc.anchor = GridBagConstraints.LINE_END;
		panel.add(new JLabel("Credits: " + customer.get_customerCredits()), gbc);

		// Subscription Info
		gbc.gridx = 0;
		gbc.gridy++;
		gbc.anchor = GridBagConstraints.LINE_END;
		panel.add(new JLabel("Subscription:"), gbc);

		gbc.gridx = 1;
		gbc.anchor = GridBagConstraints.LINE_START;
		JLabel subscriptionLabel = new JLabel(customerList.getCustomerPlan(customer));
		panel.add(subscriptionLabel, gbc);

		// Buttons
		gbc.gridx = 0;
		gbc.gridy++;
		gbc.gridwidth = 2;
		gbc.anchor = GridBagConstraints.CENTER;
		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

		JButton deleteButton = new JButton("Delete Account");
		deleteButton.addActionListener(e -> deleteAccount());
		deleteButton.setForeground(Color.RED);

		buttonPanel.add(deleteButton);
		panel.add(buttonPanel, gbc);

		add(panel);
	}

	/**
	 * Deletes the current user's account after confirmation.
	 */
	private void deleteAccount() {
		int confirm = JOptionPane.showConfirmDialog(this, 
				"Are you sure you want to delete your account? This cannot be undone.", 
				"Confirm Account Deletion", JOptionPane.YES_NO_OPTION);

		if (confirm == JOptionPane.YES_OPTION) {
			customerList.DeleteCustomer(customer.get_customerEmail());
			// Here you would delete the user's account from your database
			JOptionPane.showMessageDialog(this, "Account deleted successfully");
			dispose();
			Window parentWindow = SwingUtilities.windowForComponent(this);
			if (parentWindow instanceof HomePage) {
				((HomePage)parentWindow).logout();
			}
		}
	}
}