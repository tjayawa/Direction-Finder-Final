import javax.swing.*;
import java.awt.*;
import java.util.prefs.Preferences;

/*
Literally only exists to handle user api key input
 */
public class SecretKeyManager {
    private static final Preferences prefs = Preferences.userNodeForPackage(SecretKeyManager.class);
    private static final String KEY_NAME = "MAP_GOOGLE_API_KEY";

    public static String getApiKey(Window parent) {
        String apiKey = prefs.get(KEY_NAME, null);

        boolean isCorrect;
        try {
            isCorrect = GoogleMaps.testKey(apiKey);
        } catch (Exception e) {
            isCorrect = false;
        }
        if ((apiKey == null || apiKey.trim().isEmpty()) && !isCorrect) {
            JPasswordField passwordField = new JPasswordField(25);

            char defaultEchoChar = passwordField.getEchoChar();

            JCheckBox showPasswordCheckBox = new JCheckBox("Show API Key");
            showPasswordCheckBox.addActionListener(e -> {
                if (showPasswordCheckBox.isSelected()) {
                    passwordField.setEchoChar((char) 0);
                } else {
                    passwordField.setEchoChar(defaultEchoChar);
                }
            });

            Object[] message = {
                    "Please enter your Google API Key to continue:",
                    passwordField,
                    showPasswordCheckBox
            };

            while (true) {
                int option = JOptionPane.showConfirmDialog(
                        parent, message, "Google API Key is Required",
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
                );

                if (option != JOptionPane.OK_OPTION) {
                    return null;
                }

                String enteredKey = new String(passwordField.getPassword()).trim();

                try {
                    GoogleMaps.testKey(enteredKey);
                    prefs.put(KEY_NAME, enteredKey);
                    return enteredKey;
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(
                            parent,
                            e.getMessage(),
                            "Validation Failed",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }
        return apiKey;
    }

    public static void clearApiKey() {
        prefs.remove(KEY_NAME);
    }
}
