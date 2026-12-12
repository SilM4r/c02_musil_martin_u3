package view;

import javax.swing.*;
import java.awt.*;

public class Window extends JFrame {

    private final Panel panel;
    private final ControlPanel controlPanel;

    public Window(int width, int height) {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle("PGRF1 2024/2025");
        setLayout(new BorderLayout());

        panel = new Panel(width, height);
        controlPanel = new ControlPanel();

        add(panel, BorderLayout.CENTER);
        // panel se posouvá, když se nevejde na výšku okna
        JScrollPane scroll = new JScrollPane(controlPanel,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setPreferredSize(new Dimension(
                controlPanel.getPreferredSize().width + scroll.getVerticalScrollBar().getPreferredSize().width,
                height));
        add(scroll, BorderLayout.EAST);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        panel.setFocusable(true);
        panel.requestFocusInWindow();
    }

    public Panel getPanel() {
        return panel;
    }

    public ControlPanel getControlPanel() {
        return controlPanel;
    }
}
