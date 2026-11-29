import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import javax.swing.text.*;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.FlatClientProperties;
import java.util.ArrayList;
import java.net.URL;

public class DirectionFinder {


    /*
    I wanted to Generalize the input of Location through this LTPanel
     */
    private static class LTPanel extends JPanel {
        //Text fields are made public to easily get Text in main
        public JTextField name;
        public JTextField latitude;
        public JTextField longitude;
        //Ensures that only one SDialog is open at a time
        private static SDialog search = null;

        public LTPanel (String labelName) {
            //gaps for breathing room
            setLayout(new GridLayout(2, 2, 10, 10));
            JPanel extra = new JPanel(new BorderLayout());
            JLabel panelName = new JLabel(labelName + " Location", SwingConstants.CENTER);
            ImageIcon ico = new ImageIcon((URL) getClass().getResource("res/Pin.png"));
            //For those who are too lazy to type coordinates
            JButton fetchLocation = new JButton(ico);
            fetchLocation.setToolTipText("Fetch Location");
            fetchLocation.addActionListener(e -> {
                Window frame = SwingUtilities.getWindowAncestor(this);
                //SDialog needs ApiKey to function
                String apiKey = SecretKeyManager.getApiKey(frame);
                if (search == null && apiKey != null) {
                    search = new SDialog(frame);
                }
            });
            extra.add(panelName, BorderLayout.LINE_END);
            extra.add(fetchLocation, BorderLayout.LINE_START);
            name = new JTextField(10);
            name.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Location Name");
            latitude = new JTextField(10);
            latitude.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Latitude");
            longitude = new JTextField(10);
            longitude.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Longitude");
            add(extra);
            add(name);
            add(latitude);
            add(longitude);
        }

        //Further simplify fetching location
        private class SDialog extends JDialog {
            public SDialog(Window parent) {
                super(parent);
                setTitle("Search");

                JPanel top = new JPanel(new BorderLayout());
                JPanel buttons = new JPanel(new GridLayout(1, 2));
                ImageIcon ico = new ImageIcon((URL) getClass().getResource("/res/YourLocation.png"));
                JButton ulButton = new JButton(ico);
                ulButton.setToolTipText("Your Location");
                ico = new ImageIcon((URL) getClass().getResource("res/Search.png"));
                JButton sButton = new JButton(ico);
                sButton.setToolTipText("Search for Location");
                JTextField sBar = new JTextField();
                buttons.add(ulButton);
                buttons.add(sButton);
                top.add(buttons, BorderLayout.LINE_END);
                top.add(sBar, BorderLayout.CENTER);
                add(top, BorderLayout.NORTH);

                JPanel bottom = new JPanel(new BorderLayout());
                JLabel error = new JLabel("", SwingConstants.CENTER);
                error.setForeground(Color.red);
                error.setFont(error.getFont().deriveFont(Font.BOLD));
                JButton locate = new JButton("Locate");
                locate.setFont(locate.getFont().deriveFont(25.0f));
                bottom.add(locate, BorderLayout.LINE_END);
                bottom.add(error, BorderLayout.CENTER);
                add(bottom, BorderLayout.SOUTH);

                DefaultListModel<Location> locationsModel = new DefaultListModel<>();
                JList<Location> locationsList = new JList<>(locationsModel);
                //Rendered this way for Ease of User experience
                locationsList.setCellRenderer((jList, location, index, isSelected, cellHasFocus) -> {
                    JPanel panel = new JPanel(new GridLayout(2, 1));
                    JLabel name = new JLabel(location.getName());
                    name.setFont(name.getFont().deriveFont(15.0f));
                    JLabel info = new JLabel(location.getAddress());
                    info.setFont(info.getFont().deriveFont(10.0f));
                    info.setForeground(Color.gray);

                    panel.add(name);
                    panel.add(info);

                    panel.setBackground(isSelected ? jList.getSelectionBackground() : jList.getBackground());
                    name.setBackground(isSelected ? jList.getSelectionBackground() : jList.getBackground());
                    info.setBackground(isSelected ? jList.getSelectionBackground() : jList.getBackground());

                    return panel;
                });
                JScrollPane scrollPane = new JScrollPane(locationsList);
                add(scrollPane, BorderLayout.CENTER);

                ulButton.addActionListener(e -> {
                    try {
                        Location user = GoogleMaps.findUser();
                        name.setText(user.getName());
                        latitude.setText(String.format("%.8g", user.getLatitude()));
                        longitude.setText(String.format("%.8g", user.getLongitude()));
                        //Text fields are filled, so SDialog's job is done
                        dispose();
                    } catch (Exception ex) {
                        error.setText(ex.getMessage());
                    }
                });
                locate.addActionListener(e -> {
                    if (!locationsList.isSelectionEmpty()) {
                        Location location = locationsList.getSelectedValue();
                        name.setText(location.getName());
                        latitude.setText(String.format("%.8g", location.getLatitude()));
                        longitude.setText(String.format("%.8g", location.getLongitude()));
                        //Text fields are filled, so SDialog's job is done
                        dispose();
                    } else {
                        if (locationsModel.isEmpty()) {
                            error.setText("Search for Locations");
                        } else {
                            error.setText("Select from the Locations");
                        }
                    }
                });
                sButton.addActionListener(e -> {
                    if (!sBar.getText().matches("\\s*")) {
                        ArrayList<Location> locations = null;
                        try {
                            locations = GoogleMaps.search(sBar.getText());
                            locationsModel.clear();
                            for (Location location : locations) {
                                locationsModel.addElement(location);
                            }
                        } catch (Exception ex) {
                            error.setText(ex.getMessage());
                        }
                    } else {
                        error.setText("Put text in search Bar");
                    }
                });

                //Ensures that more SDialog can be created by making search null
                setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
                addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent e) {
                        dispose();
                    }
                });
                setSize(400, 400);
                Point location = parent.getLocation();
                //Set to appear under the button it was spawned from
                setLocation(location.x + LTPanel.this.getX(),  location.y + LTPanel.this.getY() + 74);
                setVisible(true);
            }

            @Override
            public void dispose() {
                search = null;
                super.dispose();
            }
        }

        public void reset() {
            name.setText("");
            latitude.setText("");
            longitude.setText("");
        }
    }

    public static void main(String[] args) {
        //Allow FlatLaf to be used by all the Javax Objects
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("DirectionFinder");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 400);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            //Made this a grid Layout to Separate the Input and Output Panels
            JPanel containerPanel = new JPanel(new GridLayout(1, 2, 10, 0));

            JPanel leftPanel = new JPanel(new BorderLayout());

            //Originally I wanted to have a mapPanel as well
            //That's why this redundant textPanel is here
            JPanel textPanel = new JPanel(new BorderLayout());
            //vgap is added for cleaner design
            JPanel inputPanel = new JPanel(new GridLayout(3, 1, 0, 20));
            LTPanel startInput = new LTPanel("Start");
            LTPanel endInput = new LTPanel("End");
            DefaultListModel<String> errorModel = new DefaultListModel<>();
            JList<String> errorList = new JList<>(errorModel);
            //This is to make the error list more like an error log
            //By not allowing the user to select errors
            errorList.setSelectionModel(new DefaultListSelectionModel() {
                @Override
                public void setSelectionInterval(int index0, int index1) {

                }

                @Override
                public void addSelectionInterval(int index0, int index1) {

                }
            });
            JScrollPane scrollPane = new JScrollPane(errorList);
            scrollPane.setVisible(false);

            //I wanted Errors and Warnings to have different colors in the list
            errorList.setCellRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(
                        JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {

                    Component c = super.getListCellRendererComponent(
                            list, value, index, isSelected, cellHasFocus);

                    c.setFont(c.getFont().deriveFont(Font.BOLD));

                    if (value != null && value.toString().startsWith("Error")) {
                        c.setForeground(Color.RED);
                    } else if (value != null && value.toString().startsWith("Warning")){
                        c.setForeground(Color.decode("#cfa730"));
                    } else {
                        c.setForeground(list.getForeground());
                    }

                    return c;
                }
            });

            inputPanel.add(startInput);
            inputPanel.add(endInput);
            inputPanel.add(scrollPane);

            //Made this a Leading FlowLayout to generalize all additions to the right side
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEADING));
            buttonPanel.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
            JButton calculate = new JButton("Calculate");
            JButton reset = new JButton("Reset");
            buttonPanel.add(calculate);
            buttonPanel.add(reset);

            leftPanel.add(inputPanel, BorderLayout.CENTER);
            leftPanel.add(buttonPanel, BorderLayout.SOUTH);

            JPanel rightPanel = new JPanel(new BorderLayout());

            //Made the BearingText a JTextPane for WordWrap
            JTextPane bearingText = new JTextPane();
            bearingText.setFont(bearingText.getFont().deriveFont(25.0f));
            bearingText.setText("Enter Coordinates for Bearing");
            bearingText.setEditable(false);
            bearingText.setFocusable(false);
            bearingText.setOpaque(false);
            bearingText.setBorder(null);

            //I chose the TextPane over TextArea to Center the Text
            StyledDocument doc = bearingText.getStyledDocument();
            SimpleAttributeSet center = new SimpleAttributeSet();
            StyleConstants.setAlignment(center, StyleConstants.ALIGN_CENTER);
            doc.setParagraphAttributes(0, doc.getLength(), center, false);

            //Extra Precaution to make sure Text is centered
            JPanel wrapper = new JPanel(new BorderLayout());
            wrapper.add(bearingText, BorderLayout.CENTER);

            //Result is Centered like the Text, never big enough to warrant WordWrap
            JLabel bearingResult = new JLabel("", SwingConstants.CENTER);
            bearingResult.setFont(bearingResult.getFont().deriveFont(25.0f));

            JCompass compass = new JCompass();
            compass.setVisible(false);

            rightPanel.add(wrapper, BorderLayout.NORTH);
            rightPanel.add(bearingResult, BorderLayout.SOUTH);
            rightPanel.add(compass, BorderLayout.CENTER);

            containerPanel.add(leftPanel);
            containerPanel.add(rightPanel);

            reset.addActionListener(e -> {
                bearingText.setText("Enter Coordinates for Bearing");
                bearingText.setVisible(true);
                bearingResult.setText("");
                startInput.reset();
                endInput.reset();
                scrollPane.setVisible(false);
                errorModel.clear();
                compass.setVisible(false);
            });

            calculate.addActionListener(e -> {
                //Pre-checking to avoid error and List caught errors
                boolean sIsLatitude = Location.isLatitude(startInput.latitude.getText());
                boolean sIsLongitude = Location.isLongitude(startInput.longitude.getText());
                boolean eIsLatitude = Location.isLatitude(endInput.latitude.getText());
                boolean eIsLongitude = Location.isLongitude(endInput.longitude.getText());
                boolean sNameNotBlank = !startInput.name.getText().isBlank();
                boolean eNameNotBlank = !endInput.name.getText().isBlank();
                scrollPane.setVisible(false);
                errorModel.clear();
                bearingText.setVisible(true);
                if (sIsLatitude && sIsLongitude && eIsLatitude && eIsLongitude) {
                    Location start = Location.parseLocation(
                            startInput.latitude.getText(), startInput.longitude.getText());
                    Location end = Location.parseLocation(
                            endInput.latitude.getText(), endInput.longitude.getText());

                    if (sNameNotBlank && eNameNotBlank) {
                        start.setName(startInput.name.getText().trim());
                        end.setName(endInput.name.getText().trim());
                        bearingText.setText(String.format("%s to %s", start.getName(), end.getName()));
                    } else {
                        scrollPane.setVisible(true);
                        //bearingText would just take up space if there are no names
                        bearingText.setVisible(false);
                    }

                    double bearing = Bearing.calculate(start, end);
                    bearingResult.setText(Bearing.format(bearing));
                    compass.setBearing(bearing);
                    compass.repaint();
                    compass.setVisible(true);
                } else {
                    scrollPane.setVisible(true);
                }
                if (!sIsLatitude) {
                    errorModel.addElement("Error: Enter Latitude for Start Location");
                }
                if (!sIsLongitude) {
                    errorModel.addElement("Error: Enter Longitude for Start Location");
                }
                if (!eIsLatitude) {
                    errorModel.addElement("Error: Enter Latitude for End Location");
                }
                if (!eIsLongitude) {
                    errorModel.addElement("Error: Enter Longitude for End Location");
                }
                if (!sNameNotBlank || !eNameNotBlank) {
                    if (!sNameNotBlank) {
                        errorModel.addElement("Warning: Add Start Location Name");
                    }
                    if (!eNameNotBlank) {
                        errorModel.addElement("Warning: Add End Location Name");
                    }
                }
            });

            frame.add(containerPanel);
        });
    }
}
