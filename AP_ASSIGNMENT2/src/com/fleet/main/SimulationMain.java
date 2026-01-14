package com.fleet.main;

import com.fleet.gui.HighwaySimulatorGUI;
import javax.swing.*;

public class SimulationMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            HighwaySimulatorGUI gui = new HighwaySimulatorGUI();
            gui.setVisible(true);
        });
    }
}
