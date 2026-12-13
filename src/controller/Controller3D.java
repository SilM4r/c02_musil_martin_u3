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
    // osy - jen vykreslení
    private final List<Solid> axes = new ArrayList<>();
    // tělesa - výběr a pohyb
    private final List<Solid> solids = new ArrayList<>();
    private int selectedIndex = 0;
    // false = kamera, true = těleso
    private boolean objectMode = false;

    private static final Col HIGHLIGHT_COLOR = new Col(0xffffff);

    private Camera camera;
    private Mat4 perspProj, orthoProj;
    // false = perspektivní, true = pravoúhlá
    private boolean orthographic = false;


    private static final double MOVE_STEP = 0.1;
    private static final double ROTATE_STEP = Math.toRadians(5);
    private static final double SCALE_STEP = 1.1;
    // výška viditelné oblasti u pravoúhlé projekce
    private static final double ORTHO_HEIGHT = 4;
    // úhel na pixel tažení myší
    private static final double MOUSE_SENSITIVITY = Math.toRadians(0.3);

    // jak daleko od hrany (v pixelech) jde těleso vybrat kliknutím
    private static final int GRAB_RANGE = 10;

    // poslední pozice myši při tažení
    private int lastMouseX, lastMouseY;

    public Controller3D(Panel panel, ControlPanel controlPanel) {
        this.panel = panel;
        this.controlPanel = controlPanel;

        // vytvořím kameru
        camera = new Camera()
                .withPosition(new Vec3D(0.2, -1.5, 1))
                .withAzimuth(Math.toRadians(90))
                .withZenith(Math.toRadians(-23))
                .withFirstPerson(true);

        // vytvořím projekční matice
        double aspect = panel.getRaster().getHeight() / (double) panel.getRaster().getWidth();
        perspProj = new Mat4PerspRH(
                Math.toRadians(90),
                aspect,
                0.1,
                100
                );
        // pravoúhlá - viditelný kvádr vysoký ORTHO_HEIGHT, šířka podle poměru okna
        orthoProj = new Mat4OrthoRH(ORTHO_HEIGHT / aspect, ORTHO_HEIGHT, 0.1, 100);

        // Rasterizers
        lineRasterizer = new LineRasterizerGraphics(panel.getRaster());
        // Renderer
        renderer = new Renderer(
                panel.getRaster().getWidth(),
                panel.getRaster().getHeight(),
                lineRasterizer,
                camera.getViewMatrix(),
                perspProj
        );

        // osy
        axes.add(new Axis(new Point3D(1, 0, 0), new Col(0xff0000)));
        axes.add(new Axis(new Point3D(0, 1, 0), new Col(0x00ff00)));
        axes.add(new Axis(new Point3D(0, 0, 1), new Col(0x0000ff)));

        // tělesa
        solids.add(new Cube(new Point3D(0.25, 0.25, 0.25), 0.5));
        solids.add(new Pyramid(new Point3D(-0.75, 0.5, 0), 0.5, 0.6));
        solids.add(new Cone(new Point3D(1.0, 0.75, 0), 0.25, 0.6));
        solids.add(new Cylinder(new Point3D(2.0, 1.0, 0), 0.25, 0.6));
        solids.add(new Sphere(new Point3D(-2.0, 1.5, 0.35), 0.35));

        // kubiky ze stejných 4 pevně zadaných bodů
        // p1, p4 - protilehlé vrcholy krychle, p2, p3 - mimo krychli, ať je vidět zakřivení
        Point3D p1 = new Point3D(0.5, 0, 0);
        Point3D p2 = new Point3D(1.25, 0.25, 1.0);
        Point3D p3 = new Point3D(-0.75, 0.0, 1.25);
        Point3D p4 = new Point3D(0, 0.5, 0.5);
        solids.add(new CubicCurve(CubicCurve.Type.FERGUSON, p1, p2, p3, p4, new Col(0x99ff99)));
        solids.add(new CubicCurve(CubicCurve.Type.COONS, p1, p2, p3, p4, new Col(0x9999ff)));
        solids.add(new CubicCurve(CubicCurve.Type.BEZIER, p1, p2, p3, p4, new Col(0xffcc66)));

        // parametrická křivka
        solids.add(new PolynomialCurve());

        initListeners();
        initControlPanel();

        drawScene();
    }

    private void initListeners() {
        // jinak Tab sebere Swing na přepínání fokusu
        panel.setFocusTraversalKeysEnabled(false);

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    // režim kamera / těleso
                    case KeyEvent.VK_M -> {
                        objectMode = !objectMode;
                        controlPanel.setObjectMode(objectMode);
                    }
                    // perspektivní / pravoúhlá projekce
                    case KeyEvent.VK_P -> {
                        setOrthographic(!orthographic);
                        controlPanel.setOrthographic(orthographic);
                    }
                    // další těleso
                    case KeyEvent.VK_TAB -> {
                        selectedIndex = (selectedIndex + 1) % solids.size();
                        controlPanel.setSelectedSolid(selectedIndex);
                    }
                    default -> {
                        if (objectMode)
                            moveSelectedSolid(e);
                        else
                            moveCamera(e.getKeyCode());
                    }
                }

                renderer.setView(camera.getViewMatrix());
                drawScene();
            }
        });

        // klik do scény vrátí fokus z panelu, tažení rozhlíží kamerou
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                panel.requestFocusInWindow();
                lastMouseX = e.getX();
                lastMouseY = e.getY();
            }

            // kliknutí bez tažení vybere těleso
            @Override
            public void mouseClicked(MouseEvent e) {
                int index = nearestSolid(e.getX(), e.getY());
                if (index != -1) {
                    selectedIndex = index;
                    controlPanel.setSelectedSolid(selectedIndex);
                    drawScene();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                int dx = e.getX() - lastMouseX;
                int dy = e.getY() - lastMouseY;
                lastMouseX = e.getX();
                lastMouseY = e.getY();

                // doprava = doprava (azimut dolů), nahoru = nahoru (y v okně roste dolů)
                camera = camera.addAzimuth(-dx * MOUSE_SENSITIVITY)
                        .addZenith(-dy * MOUSE_SENSITIVITY);

                renderer.setView(camera.getViewMatrix());
                drawScene();
            }
        };
        panel.addMouseListener(mouse);
        panel.addMouseMotionListener(mouse);
    }

    private void initControlPanel() {
        controlPanel.setObjectMode(objectMode);
        controlPanel.setSolids(solidNames(), selectedIndex);

        controlPanel.addModeListener(mode -> {
            objectMode = mode;
            panel.requestFocusInWindow();
        });

        controlPanel.addProjectionListener(ortho -> {
            setOrthographic(ortho);
            drawScene();
            panel.requestFocusInWindow();
        });

        controlPanel.addSelectionListener(index -> {
            selectedIndex = index;
            drawScene();
            panel.requestFocusInWindow();
        });

        controlPanel.addCreateSolidListener((type, center, params, name, color) -> {
            // bez bodu 2 jednotky před kamerou
            if (center == null)
                center = new Point3D(camera.getPosition().add(camera.getViewVector().mul(2)));
            Solid solid = type.create(center, params)
                    .setName(name)
                    .setColor(new Col(color.getRGB() & 0xffffff));
            solids.add(solid);

            // vybrat nové těleso
            selectedIndex = solids.size() - 1;
            controlPanel.setSolids(solidNames(), selectedIndex);

            drawScene();
            panel.requestFocusInWindow();
        });
    }

    // index tělesa s nejbližší hranou v okruhu GRAB_RANGE, jinak -1
    private int nearestSolid(int x, int y) {
        double minDistance = Double.MAX_VALUE;
        int minDistanceIndex = 0;
        for (int i = 0; i < solids.size(); i++) {
            double distance = renderer.distanceToSolid(solids.get(i), x, y);

            if (distance < minDistance) {
                minDistance = distance;
                minDistanceIndex = i;
            }
        }

        if (minDistance <= GRAB_RANGE) {
            return minDistanceIndex;
        } else {
            return -1;
        }
    }

    private void setOrthographic(boolean orthographic) {
        this.orthographic = orthographic;
        renderer.setProj(orthographic ? orthoProj : perspProj);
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

    // pohyb tělesa - směr podle toho, kam se kamera dívá vodorovně
    private void moveSelectedSolid(KeyEvent e) {
        Solid solid = solids.get(selectedIndex);

        // měřítko podle znaku ('=' na US klávesnici bez Shiftu)
        switch (e.getKeyChar()) {
            case '+', '=' -> solid.scale(SCALE_STEP);
            case '-' -> solid.scale(1 / SCALE_STEP);
        }

        double azimuth = camera.getAzimuth();
        Vec3D forward = new Vec3D(Math.cos(azimuth), Math.sin(azimuth), 0).mul(MOVE_STEP);
        Vec3D right = new Vec3D(Math.sin(azimuth), -Math.cos(azimuth), 0).mul(MOVE_STEP);
        Vec3D up = new Vec3D(0, 0, MOVE_STEP);

        switch (e.getKeyCode()) {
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
            // rotace kolem osy Y
            case KeyEvent.VK_T -> solid.rotateY(ROTATE_STEP);
            case KeyEvent.VK_G -> solid.rotateY(-ROTATE_STEP);
        }
    }

    private void drawScene() {
        panel.getRaster().clear();

        // vybrané těleso zvýrazněné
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
