package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.Renderer;
import solid.*;
import transforms.*;
import view.Panel;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Controller3D {
    private final Panel panel;
    // Rasterizers
    private LineRasterizer lineRasterizer;
    // Renderers
    private Renderer renderer;
    // Solids
    //axes
    private Solid axisX, axisY, axisZ;
    //cube
    private Solid cube;
    //pyramid
    private Solid pyramid;
    //cone
    private Solid cone;
    //cylinder
    private Solid cylinder;
    //sphere
    private Solid sphere;

    private Camera camera;
    private Mat4 proj;


    private static final double MOVE_STEP = 0.1;
    private static final double ROTATE_STEP = Math.toRadians(5);

    public Controller3D(Panel panel) {
        this.panel = panel;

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
        axisX = new Axis(new Point3D(1, 0, 0), new Col(0xff0000));
        axisY = new Axis(new Point3D(0, 1, 0), new Col(0x00ff00));
        axisZ = new Axis(new Point3D(0, 0, 1), new Col(0x0000ff));

        //cube
        cube = new Cube(new Point3D(0.25, 0.25, 0.25), 0.5);

        //pyramid
        pyramid = new Pyramid(new Point3D(-0.75, 0.5, 0), 0.5, 0.6);

        //cone
        cone = new Cone(new Point3D(1.0, 0.75, 0), 0.25, 0.6);

        //cylinder
        cylinder = new Cylinder(new Point3D(2.0, 1.0, 0), 0.25, 0.6);

        //sphere
        sphere = new Sphere(new Point3D(-2.0, 1.5, 0.35), 0.35);

        initListeners();

        drawScene();
    }

    private void initListeners() {
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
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


                renderer.setView(camera.getViewMatrix());
                drawScene();
            }
        });
    }

    private void drawScene() {
        panel.getRaster().clear();

        renderer.render(cube);
        renderer.render(pyramid);
        renderer.render(cone);
        renderer.render(cylinder);
        renderer.render(sphere);
        // osy nakonec, ať je tělesa nepřekryjí !!!
        renderer.render(axisX);
        renderer.render(axisY);
        renderer.render(axisZ);

        panel.repaint();
    }
}
