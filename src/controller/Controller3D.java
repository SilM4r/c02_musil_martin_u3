package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.Renderer;
import solid.*;
import transforms.*;
import view.ControlPanel;
import view.Panel;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class Controller3D {
    private final Panel panel;
    private final ControlPanel controlPanel;
    // Rasterizers
    private LineRasterizer lineRasterizer;
    // Renderers
    private Renderer renderer;
    // Solids
    // osy - jen se vykreslují, vybrat ani posunout nejdou
    private final List<Solid> axes = new ArrayList<>();
    // tělesa scény - dají se vybírat a hýbat s nimi
    private final List<Solid> solids = new ArrayList<>();
    private int selectedIndex = 0;
    // false = klávesy hýbou kamerou, true = hýbou vybraným tělesem
    private boolean objectMode = false;

    private static final Col HIGHLIGHT_COLOR = new Col(0xffffff);

    private Camera camera;
    private Mat4 proj;


    private static final double MOVE_STEP = 0.1;
    private static final double ROTATE_STEP = Math.toRadians(5);

    public Controller3D(Panel panel, ControlPanel controlPanel) {
        this.panel = panel;
        this.controlPanel = controlPanel;

        // vytvořím kameru
        camera = new Camera()
                .withPosition(new Vec3D(0.2, -1.5, 1))
                .withAzimuth(Math.toRadians(90))
                .withZenith(Math.toRadians(-23))
                .withFirstPerson(true);

        // vytvořím projekční matici
        proj = new Mat4PerspRH(
                Math.toRadians(90),
                panel.getRaster().getHeight() / (double) panel.getRaster().getWidth(),
                0.1,
                100
                );

        // Rasterizers
        lineRasterizer = new LineRasterizerGraphics(panel.getRaster());
        // Renderer
        renderer = new Renderer(
                panel.getRaster().getWidth(),
                panel.getRaster().getHeight(),
                lineRasterizer,
                camera.getViewMatrix(),
                proj
        );

        // osy
        axes.add(new Axis(new Point3D(1, 0, 0), new Col(0xff0000)));
        axes.add(new Axis(new Point3D(0, 1, 0), new Col(0x00ff00)));
        axes.add(new Axis(new Point3D(0, 0, 1), new Col(0x0000ff)));

        // tělesa - nové těleso stačí přidat sem, výběr i pohyb fungují samy
        solids.add(new Cube(new Point3D(0.25, 0.25, 0.25), 0.5));
        solids.add(new Pyramid(new Point3D(-0.75, 0.5, 0), 0.5, 0.6));
        solids.add(new Cone(new Point3D(1.0, 0.75, 0), 0.25, 0.6));
        solids.add(new Cylinder(new Point3D(2.0, 1.0, 0), 0.25, 0.6));
        solids.add(new Sphere(new Point3D(-2.0, 1.5, 0.35), 0.35));

        initListeners();
        initControlPanel();

        drawScene();
    }

    private void initListeners() {
        // jinak si Tab sebere Swing na přepínání fokusu a do keyPressed nedojde
        panel.setFocusTraversalKeysEnabled(false);

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    // přepnutí režimu kamera / těleso
                    case KeyEvent.VK_M -> {
                        objectMode = !objectMode;
                        controlPanel.setObjectMode(objectMode);
                    }
                    // výběr dalšího tělesa
                    case KeyEvent.VK_TAB -> {
                        selectedIndex = (selectedIndex + 1) % solids.size();
                        controlPanel.setSelectedSolid(selectedIndex);
                    }
                    default -> {
                        if (objectMode)
                            moveSelectedSolid(e.getKeyCode());
                        else
                            moveCamera(e.getKeyCode());
                    }
                }

                renderer.setView(camera.getViewMatrix());
                drawScene();
            }
        });

        // kliknutí do scény vrátí fokus z bočního panelu (např. z pole Název), ať zase fungují klávesy
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                panel.requestFocusInWindow();
            }
        });
    }

    private void initControlPanel() {
        controlPanel.setObjectMode(objectMode);
        controlPanel.setSolids(solidNames(), selectedIndex);

        controlPanel.addModeListener(mode -> {
            objectMode = mode;
            panel.requestFocusInWindow();
        });

        controlPanel.addSelectionListener(index -> {
            selectedIndex = index;
            drawScene();
            panel.requestFocusInWindow();
        });

        controlPanel.addCreateSolidListener((type, center, params, name, color) -> {
            // bez zadaného bodu se těleso objeví 2 jednotky před kamerou, ať je hned vidět
            if (center == null)
                center = new Point3D(camera.getPosition().add(camera.getViewVector().mul(2)));
            Solid solid = type.create(center, params)
                    .setName(name)
                    .setColor(new Col(color.getRGB() & 0xffffff));
            solids.add(solid);

            // nové těleso rovnou vybereme
            selectedIndex = solids.size() - 1;
            controlPanel.setSolids(solidNames(), selectedIndex);

            drawScene();
            panel.requestFocusInWindow();
        });
    }

    private List<String> solidNames() {
        List<String> names = new ArrayList<>();
        for (Solid solid : solids)
            names.add(solid.getName());
        return names;
    }

    private void moveCamera(int keyCode) {
        switch (keyCode) {
            // pohyb kamery
            case KeyEvent.VK_W -> camera = camera.forward(MOVE_STEP);
            case KeyEvent.VK_S -> camera = camera.backward(MOVE_STEP);
            case KeyEvent.VK_A -> camera = camera.left(MOVE_STEP);
            case KeyEvent.VK_D -> camera = camera.right(MOVE_STEP);
            case KeyEvent.VK_SHIFT -> camera = camera.up(MOVE_STEP);
            case KeyEvent.VK_CONTROL -> camera = camera.down(MOVE_STEP);
            // otáčení kamery doleva / doprava
            case KeyEvent.VK_Q -> camera = camera.addAzimuth(ROTATE_STEP);
            case KeyEvent.VK_E -> camera = camera.addAzimuth(-ROTATE_STEP);
            // náklon kamery nahoru / dolů
            case KeyEvent.VK_R -> camera = camera.addZenith(ROTATE_STEP);
            case KeyEvent.VK_F -> camera = camera.addZenith(-ROTATE_STEP);
        }
    }

    /**
     * Pohyb vybraného tělesa stejnými klávesami jako kamera.
     * Dopředu / doleva se bere podle toho, kam se dívá kamera (jen vodorovně),
     * takže W těleso vždy odsune od pozorovatele, ať je kamera natočená jakkoli.
     */
    private void moveSelectedSolid(int keyCode) {
        Solid solid = solids.get(selectedIndex);

        double azimuth = camera.getAzimuth();
        Vec3D forward = new Vec3D(Math.cos(azimuth), Math.sin(azimuth), 0).mul(MOVE_STEP);
        Vec3D right = new Vec3D(Math.sin(azimuth), -Math.cos(azimuth), 0).mul(MOVE_STEP);
        Vec3D up = new Vec3D(0, 0, MOVE_STEP);

        switch (keyCode) {
            // posun tělesa
            case KeyEvent.VK_W -> solid.translate(forward);
            case KeyEvent.VK_S -> solid.translate(forward.mul(-1));
            case KeyEvent.VK_A -> solid.translate(right.mul(-1));
            case KeyEvent.VK_D -> solid.translate(right);
            case KeyEvent.VK_SHIFT -> solid.translate(up);
            case KeyEvent.VK_CONTROL -> solid.translate(up.mul(-1));
            // otáčení tělesa kolem svislé osy
            case KeyEvent.VK_Q -> solid.rotateZ(ROTATE_STEP);
            case KeyEvent.VK_E -> solid.rotateZ(-ROTATE_STEP);
            // náklon tělesa
            case KeyEvent.VK_R -> solid.rotateX(ROTATE_STEP);
            case KeyEvent.VK_F -> solid.rotateX(-ROTATE_STEP);
        }
    }

    private void drawScene() {
        panel.getRaster().clear();

        // vybrané těleso se vykreslí zvýrazňující barvou
        for (int i = 0; i < solids.size(); i++) {
            if (i == selectedIndex)
                renderer.render(solids.get(i), HIGHLIGHT_COLOR);
            else
                renderer.render(solids.get(i));
        }
        // osy nakonec, ať je tělesa nepřekryjí !!!
        for (Solid axis : axes)
            renderer.render(axis);

        panel.repaint();
    }
}
