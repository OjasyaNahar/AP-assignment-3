package com.fleet.gui;

import com.fleet.interfaces.FuelConsumable;
import com.fleet.simulation.VehicleSimulator;
import com.fleet.vehicles.abstracts.Vehicle;

import javax.swing.*;
import java.awt.*;

public class VehiclePanel extends JPanel {
    private VehicleSimulator simulator;
    private JLabel idLabel;
    private JLabel typeLabel;
    private JLabel mileageLabel;
    private JLabel fuelLabel;
    private JLabel statusLabel;
    private JButton pauseResumeButton;
    private JButton refuelButton;

    // Pastel colors
    private final Color PASTEL_GREEN = new Color(228, 241, 215);  // #E4F1D7
    private final Color PASTEL_YELLOW = new Color(249, 219, 145); // #F9DB91
    private final Color PASTEL_BLUE = new Color(187, 215, 221);   // #BBD7DD

    public VehiclePanel(VehicleSimulator simulator) {
        this.simulator = simulator;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        setBackground(PASTEL_GREEN);

        Vehicle vehicle = simulator.getVehicle();

        JPanel infoPanel = new JPanel(new GridLayout(5, 1, 5, 5));
        infoPanel.setBackground(PASTEL_GREEN);

        idLabel = new JLabel("ID: " + vehicle.getId());
        idLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 14));  // Comic Sans

        typeLabel = new JLabel("Type: " + vehicle.getClass().getSimpleName());
        typeLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));  // Comic Sans

        mileageLabel = new JLabel("Mileage: 0.0 km");
        mileageLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));  // Comic Sans

        fuelLabel = new JLabel("Fuel: N/A");
        fuelLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));  // Comic Sans

        statusLabel = new JLabel("Status: Running");
        statusLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 12));  // Comic Sans
        statusLabel.setForeground(new Color(0, 120, 0));

        infoPanel.add(idLabel);
        infoPanel.add(typeLabel);
        infoPanel.add(mileageLabel);
        infoPanel.add(fuelLabel);
        infoPanel.add(statusLabel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        buttonPanel.setBackground(PASTEL_GREEN);

        // PAUSE/RESUME BUTTON - Pastel Blue
        pauseResumeButton = createColoredButton("Pause", PASTEL_BLUE, new Color(40, 40, 40));
        pauseResumeButton.addActionListener(e -> togglePauseResume());

        // REFUEL BUTTON - Pastel Yellow
        refuelButton = createColoredButton("Refuel", PASTEL_YELLOW, new Color(40, 40, 40));
        refuelButton.setEnabled(vehicle instanceof FuelConsumable);
        refuelButton.addActionListener(e -> refuelVehicle());

        buttonPanel.add(pauseResumeButton);
        buttonPanel.add(refuelButton);

        add(infoPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JButton createColoredButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (isEnabled()) {
                    g2.setColor(bgColor);
                } else {
                    g2.setColor(new Color(200, 200, 200));
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 5, 5);

                g2.setColor(isEnabled() ? fgColor : new Color(140, 140, 140));
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);

                g2.dispose();
            }
        };

        button.setFont(new Font("Comic Sans MS", Font.BOLD, 12));  // Comic Sans
        button.setPreferredSize(new Dimension(90, 30));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void togglePauseResume() {
        if (simulator.isPaused()) {
            simulator.resume();
            pauseResumeButton.setText("Pause");
        } else {
            simulator.pause();
            pauseResumeButton.setText("Resume");
        }
    }

    private void refuelVehicle() {
        String input = JOptionPane.showInputDialog(this, "Enter fuel amount (liters):",
                "Refuel", JOptionPane.QUESTION_MESSAGE);
        if (input != null && !input.trim().isEmpty()) {
            try {
                double amount = Double.parseDouble(input.trim());
                if (amount > 0) {
                    simulator.refuelVehicle(amount);
                    JOptionPane.showMessageDialog(this, "Vehicle refueled with " + amount + " liters",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Amount must be positive",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid number format",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void updateDisplay() {
        Vehicle vehicle = simulator.getVehicle();

        mileageLabel.setText(String.format("Mileage: %.2f km", vehicle.getCurrentMileage()));

        if (vehicle instanceof FuelConsumable) {
            FuelConsumable fuelVehicle = (FuelConsumable) vehicle;
            fuelLabel.setText(String.format("Fuel: %.2f L", fuelVehicle.getFuelLevel()));

            if (fuelVehicle.getFuelLevel() <= 0) {
                statusLabel.setText("Status: Out of Fuel");
                statusLabel.setForeground(Color.RED);
            } else if (simulator.isPaused()) {
                statusLabel.setText("Status: Paused");
                statusLabel.setForeground(new Color(200, 100, 0));
            } else {
                statusLabel.setText("Status: Running");
                statusLabel.setForeground(new Color(0, 120, 0));
            }
        } else {
            fuelLabel.setText("Fuel: N/A");
            if (simulator.isPaused()) {
                statusLabel.setText("Status: Paused");
                statusLabel.setForeground(new Color(200, 100, 0));
            } else {
                statusLabel.setText("Status: Running");
                statusLabel.setForeground(new Color(0, 120, 0));
            }
        }
    }
}
