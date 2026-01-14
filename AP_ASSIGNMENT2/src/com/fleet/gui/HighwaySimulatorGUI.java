package com.fleet.gui;

import com.fleet.simulation.HighwayCounter;
import com.fleet.simulation.SimulationController;
import com.fleet.simulation.VehicleSimulator;
import com.fleet.vehicles.abstracts.Vehicle;
import com.fleet.vehicles.land.Car;
import com.fleet.vehicles.land.Truck;
import com.fleet.vehicles.land.Bus;
import com.fleet.vehicles.air.Airplane;
import com.fleet.vehicles.water.CargoShip;
import com.fleet.interfaces.FuelConsumable;
import com.fleet.interfaces.PassengerCarrier;
import com.fleet.interfaces.CargoCarrier;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class HighwaySimulatorGUI extends JFrame {
    private SimulationController controller;
    private HighwayCounter counter;
    private List<VehiclePanel> vehiclePanels;
    private JLabel counterLabel;
    private JLabel syncStatusLabel;
    private JButton startButton;
    private JButton stopButton;
    private JButton toggleSyncButton;
    private Timer updateTimer;
    private JPanel vehicleContainerPanel;

    // Pastel background
    private final Color BABY_PINK = new Color(252, 232, 231); // FCE8E7

    public HighwaySimulatorGUI() {
        counter = new HighwayCounter(false);
        controller = new SimulationController(counter);
        vehiclePanels = new ArrayList<>();

        initComponents();
        initializeDemoVehicles();   // now creates 500 vehicles
        startUpdateTimer();
    }

    private void initComponents() {
        setTitle("Fleet Highway Simulator - Assignment 3");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BABY_PINK);

        JPanel topPanel = createTopPanel();
        JScrollPane centerScrollPane = createCenterPanel();

        add(topPanel, BorderLayout.NORTH);
        add(centerScrollPane, BorderLayout.CENTER);

        setSize(1200, 800);
        setLocationRelativeTo(null);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(BABY_PINK);

        // Title
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(BABY_PINK);
        JLabel titleLabel = new JLabel("Fleet Highway Simulator");
        titleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 24));
        titlePanel.add(titleLabel);

        // Info row
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        infoPanel.setBackground(BABY_PINK);

        counterLabel = new JLabel("Highway Counter: 0.00 km");
        counterLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 16));

        syncStatusLabel = new JLabel("Synchronization OFF");
        syncStatusLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 16));
        syncStatusLabel.setForeground(Color.RED);

        infoPanel.add(counterLabel);
        infoPanel.add(new JSeparator(SwingConstants.VERTICAL));
        infoPanel.add(syncStatusLabel);

        // Control buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttonPanel.setBackground(BABY_PINK);

        startButton = createColoredButton("Start Simulation", new Color(76, 175, 80), Color.WHITE);
        startButton.addActionListener(e -> startSimulation());

        stopButton = createColoredButton("Stop Simulation", new Color(244, 67, 54), Color.WHITE);
        stopButton.setEnabled(false);
        stopButton.addActionListener(e -> stopSimulation());

        toggleSyncButton = createColoredButton("Enable Synchronization", new Color(33, 150, 243), Color.WHITE);
        toggleSyncButton.addActionListener(e -> toggleSynchronization());

        buttonPanel.add(startButton);
        buttonPanel.add(stopButton);
        buttonPanel.add(toggleSyncButton);

        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(infoPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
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
                    g2.setColor(new Color(180, 180, 180));
                }

                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 5, 5);

                g2.setColor(isEnabled() ? fgColor : Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);

                g2.dispose();
            }
        };

        button.setFont(new Font("Comic Sans MS", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(180, 35));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JScrollPane createCenterPanel() {
        // Many vehicles -> grid with many rows, 2 columns
        vehicleContainerPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        vehicleContainerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        vehicleContainerPanel.setBackground(BABY_PINK);

        JScrollPane scrollPane = new JScrollPane(vehicleContainerPanel);
        scrollPane.setBackground(BABY_PINK);
        scrollPane.getViewport().setBackground(BABY_PINK);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        return scrollPane;
    }

    /**
     * UPDATED: create 500 vehicles instead of just 6.
     * The first 6 are the original ones; the rest are extra Cars.
     */
    private void initializeDemoVehicles() {
        try {
            List<Vehicle> vehicles = new ArrayList<>();

            // Original 6 demo vehicles
            vehicles.add(new Car("CAR001", "Toyota Camry"));
            vehicles.add(new Car("CAR002", "Honda Accord"));
            vehicles.add(new Truck("TRUCK001", "Ford F-150"));
            vehicles.add(new Bus("BUS001", "Mercedes Sprinter"));
            vehicles.add(new Airplane("PLANE001", "Boeing 737"));
            vehicles.add(new CargoShip("SHIP001", "Atlantic Cargo"));

            // Extra vehicles to reach 500 total
            // 500 - 6 = 494 extra
            for (int i = 3; i <= 496; i++) {
                String id = String.format("CAR%03d", i);
                vehicles.add(new Car(id, "Generic Car " + i));
            }

            // Initialize state for all vehicles
            for (Vehicle v : vehicles) {
                if (v instanceof FuelConsumable) {
                    ((FuelConsumable) v).refuel(100);
                }
                if (v instanceof PassengerCarrier) {
                    ((PassengerCarrier) v).boardPassengers(5);
                }
                if (v instanceof CargoCarrier && !(v instanceof PassengerCarrier)) {
                    ((CargoCarrier) v).loadCargo(1000);
                }
            }

            // EXACT 1 km per second per vehicle: distancePerUpdate = 1.0 km, interval = 1000 ms
            for (Vehicle v : vehicles) {
                controller.addVehicle(v, 1.0, 1000);
            }

            for (VehicleSimulator simulator : controller.getSimulators()) {
                VehiclePanel vehiclePanel = new VehiclePanel(simulator);
                vehiclePanels.add(vehiclePanel);
                vehicleContainerPanel.add(vehiclePanel);
            }

            vehicleContainerPanel.revalidate();
            vehicleContainerPanel.repaint();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Error initializing vehicles: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void startSimulation() {
        controller.startSimulation();
        startButton.setEnabled(false);
        stopButton.setEnabled(true);
        toggleSyncButton.setEnabled(false);
    }

    private void stopSimulation() {
        controller.stopSimulation();
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
        toggleSyncButton.setEnabled(true);
    }

    private void toggleSynchronization() {
        boolean currentSync = counter.isUsingSynchronization();
        counter.setUseSynchronization(!currentSync);

        if (counter.isUsingSynchronization()) {
            syncStatusLabel.setText("Synchronization ON");
            syncStatusLabel.setForeground(new Color(0, 150, 0));
            toggleSyncButton.setText("Disable Synchronization");
        } else {
            syncStatusLabel.setText("Synchronization OFF");
            syncStatusLabel.setForeground(Color.RED);
            toggleSyncButton.setText("Enable Synchronization");
        }

        counter.reset();
        counterLabel.setText("Highway Counter: 0.00 km");
    }

    private void startUpdateTimer() {
        updateTimer = new Timer(100, e -> updateDisplay());
        updateTimer.start();
    }

    private void updateDisplay() {
        counterLabel.setText(String.format("Highway Counter: %.2f km", counter.getTotalKilometers()));
        for (VehiclePanel panel : vehiclePanels) {
            panel.updateDisplay();
        }
    }

    @Override
    public void dispose() {
        if (updateTimer != null) {
            updateTimer.stop();
        }
        controller.stopSimulation();
        super.dispose();
    }
}
