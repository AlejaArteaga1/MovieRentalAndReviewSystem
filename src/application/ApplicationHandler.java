package application;

import java.io.IOException;
import interfaceGUI.*;

import javax.swing.SwingUtilities;

public class ApplicationHandler {
	/**
     * Main entry point for the application.
     * Creates and displays the login/registration form.
     * @param args Command line arguments
     * @throws IOException If there's an error loading the interface
     */
	public static void main(String[] args) throws IOException {
		SwingUtilities.invokeLater(() -> {
			LoginAndRegistrationForm authScreen = new LoginAndRegistrationForm();
            authScreen.setVisible(true);
        });
	}
		
}
