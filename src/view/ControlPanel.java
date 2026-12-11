package view;

import solid.SolidType;
import transforms.Point3D;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Boční panel; změny posílá controlleru přes listenery, controller do něj zpětně promítá stav kláves. */
public class ControlPanel extends JPanel {

    /** Co se má stát po kliknutí na „Vytvořit“. */
    public interface CreateSolidListener {
        /**
         * @param center bod zadaný v panelu, nebo null = vytvořit před kamerou
         * @param params hodnoty parametrů ve stejném pořadí jako type.getParams()
         */
        void create(SolidType type, Point3D center, double[] params, String name, Color color);
    }

    private final JRadioButton radioCamera;
    private final JRadioButton radioSolid;

    private final JComboBox<String> comboSolids;
    // při programové změně výběru nesmí listener poslat změnu zpátky controlleru
    private boolean updatingSolids = false;

    private final JComboBox<SolidType> comboType;
    private final JPanel createPanel;

    // střed / bod, kolem kterého se těleso vytvoří
    private final JLabel labelCenter;
    private final JCheckBox checkInFrontOfCamera;
    private final JSpinner spinnerX, spinnerY, spinnerZ;

    // pole parametrů - přestaví se podle vybraného typu tělesa
    private final JPanel paramsPanel;
    private final List<JSpinner> paramSpinners = new ArrayList<>();

    private final JTextField fieldName;
    private Color newSolidColor = new Color(0x66ccff);
    private final JButton btnColor;
    private final ColorIcon colorIcon;
    private final JButton btnCreate;

    public ControlPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setPreferredSize(new Dimension(240, 600));

        // režim ovládání
        JPanel modePanel = new JPanel();
        modePanel.setLayout(new BoxLayout(modePanel, BoxLayout.Y_AXIS));
        modePanel.setBorder(new TitledBorder("Ovládání [M]"));
        modePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        radioCamera = new JRadioButton("Kamera", true);
        radioSolid = new JRadioButton("Těleso");
        radioCamera.setFocusable(false);
        radioSolid.setFocusable(false);

        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(radioCamera);
        modeGroup.add(radioSolid);

        modePanel.add(radioCamera);
        modePanel.add(Box.createVerticalStrut(4));
        modePanel.add(radioSolid);

        // výběr tělesa
        JPanel selectPanel = new JPanel();
        selectPanel.setLayout(new BoxLayout(selectPanel, BoxLayout.Y_AXIS));
        selectPanel.setBorder(new TitledBorder("Vybrané těleso [Tab]"));
        selectPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        comboSolids = new JComboBox<>();
        comboSolids.setFocusable(false);
        comboSolids.setMaximumSize(new Dimension(Integer.MAX_VALUE, comboSolids.getPreferredSize().height));
        selectPanel.add(comboSolids);

        // nové těleso
        createPanel = new FitHeightPanel();
        createPanel.setLayout(new BoxLayout(createPanel, BoxLayout.Y_AXIS));
        createPanel.setBorder(new TitledBorder("Nové těleso"));
        createPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        comboType = new JComboBox<>(SolidType.values());
        comboType.setFocusable(false);
        comboType.setAlignmentX(Component.LEFT_ALIGNMENT);
        comboType.setMaximumSize(new Dimension(Integer.MAX_VALUE, comboType.getPreferredSize().height));
        comboType.addActionListener(e -> rebuildParams());

        // střed
        labelCenter = new JLabel();
        labelCenter.setAlignmentX(Component.LEFT_ALIGNMENT);

        checkInFrontOfCamera = new JCheckBox("Před kamerou", true);
        checkInFrontOfCamera.setToolTipText("Těleso se vytvoří 2 jednotky před kamerou, zadaný bod se nepoužije");
        checkInFrontOfCamera.setFocusable(false);
        checkInFrontOfCamera.setAlignmentX(Component.LEFT_ALIGNMENT);

        spinnerX = createSpinner(0, -100, 0.1, false);
        spinnerY = createSpinner(0, -100, 0.1, false);
        spinnerZ = createSpinner(0, -100, 0.1, false);
        JPanel centerPanel = new FitHeightPanel();
        centerPanel.setLayout(new GridLayout(0, 2, 4, 4));
        centerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(new JLabel("x:"));
        centerPanel.add(spinnerX);
        centerPanel.add(new JLabel("y:"));
        centerPanel.add(spinnerY);
        centerPanel.add(new JLabel("z:"));
        centerPanel.add(spinnerZ);

        // zadaný bod jde upravit jen když se netvoří před kamerou
        checkInFrontOfCamera.addActionListener(e -> updateCenterEnabled());
        updateCenterEnabled();

        // parametry
        paramsPanel = new FitHeightPanel();
        paramsPanel.setLayout(new GridLayout(0, 2, 4, 4));
        paramsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel labelName = new JLabel("Název:");
        labelName.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldName = new JTextField();
        fieldName.setToolTipText("Když zůstane prázdné, použije se název typu");
        fieldName.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldName.setMaximumSize(new Dimension(Integer.MAX_VALUE, fieldName.getPreferredSize().height));

        colorIcon = new ColorIcon(newSolidColor, 18);
        btnColor = new JButton(" Barva: " + formatHex(newSolidColor), colorIcon);
        btnColor.setToolTipText("Kliknutím vyberete barvu nového tělesa");
        btnColor.setFocusable(false);
        btnColor.setHorizontalAlignment(SwingConstants.LEFT);
        btnColor.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnColor.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnColor.getPreferredSize().height));
        btnColor.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(this, "Vyberte barvu tělesa", newSolidColor);
            if (chosen != null)
                setNewSolidColor(chosen);
        });

        btnCreate = new JButton("Vytvořit");
        btnCreate.setToolTipText("Vytvoří těleso před kamerou");
        btnCreate.setFocusable(false);
        btnCreate.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCreate.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnCreate.getPreferredSize().height));

        createPanel.add(comboType);
        createPanel.add(Box.createVerticalStrut(6));
        createPanel.add(labelCenter);
        createPanel.add(checkInFrontOfCamera);
        createPanel.add(centerPanel);
        createPanel.add(Box.createVerticalStrut(6));
        createPanel.add(paramsPanel);
        createPanel.add(Box.createVerticalStrut(6));
        createPanel.add(labelName);
        createPanel.add(fieldName);
        createPanel.add(Box.createVerticalStrut(6));
        createPanel.add(btnColor);
        createPanel.add(Box.createVerticalStrut(6));
        createPanel.add(btnCreate);

        // nápověda ke klávesám
        JPanel helpPanel = new JPanel();
        helpPanel.setLayout(new BoxLayout(helpPanel, BoxLayout.Y_AXIS));
        helpPanel.setBorder(new TitledBorder("Klávesy"));
        helpPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        helpPanel.add(new JLabel("<html>WSAD – pohyb<br>Shift / Ctrl – nahoru / dolů<br>"
                + "Q / E – otočení<br>R / F – náklon</html>"));

        // BoxLayout jinak panely neroztáhne na šířku sidebaru
        modePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, modePanel.getPreferredSize().height));
        selectPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, selectPanel.getPreferredSize().height));
        rebuildParams();   // naplní pole parametrů podle výchozího typu
        helpPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, helpPanel.getPreferredSize().height));

        add(modePanel);
        add(Box.createVerticalStrut(8));
        add(selectPanel);
        add(Box.createVerticalStrut(8));
        add(createPanel);
        add(Box.createVerticalStrut(8));
        add(helpPanel);
        add(Box.createVerticalGlue());
    }

    private JSpinner createSpinner(double value, double min, double step, boolean integer) {
        SpinnerNumberModel model = integer
                ? new SpinnerNumberModel((int) value, (int) min, 1000, (int) step)
                : new SpinnerNumberModel(value, min, 100.0, step);
        JSpinner spinner = new JSpinner(model);
        if (!integer)
            spinner.setEditor(new JSpinner.NumberEditor(spinner, "0.0#"));
        return spinner;
    }

    private void updateCenterEnabled() {
        boolean enabled = !checkInFrontOfCamera.isSelected();
        spinnerX.setEnabled(enabled);
        spinnerY.setEnabled(enabled);
        spinnerZ.setEnabled(enabled);
    }

    /** Vytvoří vstupní pole pro parametry vybraného typu tělesa. */
    private void rebuildParams() {
        SolidType type = (SolidType) comboType.getSelectedItem();
        labelCenter.setText(type.getCenterLabel() + ":");

        paramsPanel.removeAll();
        paramSpinners.clear();
        for (SolidType.Param param : type.getParams()) {
            JSpinner spinner = createSpinner(param.defaultValue(), param.min(), param.step(), param.integer());
            paramsPanel.add(new JLabel(param.label() + ":"));
            paramsPanel.add(spinner);
            paramSpinners.add(spinner);
        }

        // různé typy mají různý počet parametrů - panel se musí znovu rozvrhnout
        revalidate();
        repaint();
    }

    private String formatHex(Color c) {
        return String.format("#%06X", (0xFFFFFF & c.getRGB()));
    }

    private void setNewSolidColor(Color color) {
        this.newSolidColor = color;
        colorIcon.setColor(color);
        btnColor.setText(" Barva: " + formatHex(color));
        btnColor.repaint();
    }

    // ---------- stav promítaný z controlleru ----------

    public void setObjectMode(boolean objectMode) {
        if (objectMode)
            radioSolid.setSelected(true);
        else
            radioCamera.setSelected(true);
    }

    /** Naplní seznam těles a vybere zadané. */
    public void setSolids(List<String> names, int selectedIndex) {
        updatingSolids = true;
        comboSolids.removeAllItems();
        for (String name : names)
            comboSolids.addItem(name);
        comboSolids.setSelectedIndex(selectedIndex);
        updatingSolids = false;
    }

    public void setSelectedSolid(int index) {
        updatingSolids = true;
        comboSolids.setSelectedIndex(index);
        updatingSolids = false;
    }

    // ---------- listenery pro controller ----------

    /** Posílá true = režim těleso, false = režim kamera. */
    public void addModeListener(Consumer<Boolean> listener) {
        radioCamera.addActionListener(e -> listener.accept(false));
        radioSolid.addActionListener(e -> listener.accept(true));
    }

    /** Posílá index tělesa vybraného v seznamu. */
    public void addSelectionListener(Consumer<Integer> listener) {
        comboSolids.addActionListener(e -> {
            if (!updatingSolids && comboSolids.getSelectedIndex() >= 0)
                listener.accept(comboSolids.getSelectedIndex());
        });
    }

    public void addCreateSolidListener(CreateSolidListener listener) {
        btnCreate.addActionListener(e -> {
            SolidType type = (SolidType) comboType.getSelectedItem();
            String name = fieldName.getText().trim();
            if (name.isEmpty())
                name = type.getLabel();

            Point3D center = null;
            if (!checkInFrontOfCamera.isSelected())
                center = new Point3D(
                        ((Number) spinnerX.getValue()).doubleValue(),
                        ((Number) spinnerY.getValue()).doubleValue(),
                        ((Number) spinnerZ.getValue()).doubleValue());

            double[] params = new double[paramSpinners.size()];
            for (int i = 0; i < params.length; i++)
                params[i] = ((Number) paramSpinners.get(i).getValue()).doubleValue();

            listener.create(type, center, params, name, newSolidColor);
            fieldName.setText("");
        });
    }

    /**
     * Panel, který se v BoxLayoutu roztáhne na šířku, ale na výšku jen podle obsahu.
     * Výška se počítá pokaždé znovu, takže sedí i když se obsah mění (pole parametrů).
     */
    private static class FitHeightPanel extends JPanel {
        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }
    }

    // čtvereček s vybranou barvou na tlačítku
    private static class ColorIcon implements Icon {
        private Color color;
        private final int size;

        public ColorIcon(Color color, int size) {
            this.color = color;
            this.size = size;
        }

        public void setColor(Color color) {
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(color);
            g2.fillRect(x, y, size, size);
            g2.setColor(Color.DARK_GRAY);
            g2.drawRect(x, y, size - 1, size - 1);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }
}
