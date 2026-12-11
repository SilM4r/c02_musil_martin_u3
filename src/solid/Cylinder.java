package solid;

import transforms.Col;
import transforms.Point3D;

public class Cylinder extends Solid {

    private static final int DEFAULT_SEGMENTS = 16;

    // baseCenter - střed spodní podstavy, height - výška v ose z
    public Cylinder(Point3D baseCenter, double radius, double height) {
        this(baseCenter, radius, height, DEFAULT_SEGMENTS);
    }

    // segments - počet úseček kružnice podstavy
    public Cylinder(Point3D baseCenter, double radius, double height, int segments) {
        color = new Col(0xff8800);
        name = "válec";

        double x = baseCenter.getX();
        double y = baseCenter.getY();
        double z = baseCenter.getZ();

        // naplnit vb
        // spodní podstava
        for (int i = 0; i < segments; i++) {
            double angle = 2 * Math.PI * i / segments;
            vb.add(new Point3D(
                    x + radius * Math.cos(angle),
                    y + radius * Math.sin(angle),
                    z));
        }
        // horní podstava
        for (int i = 0; i < segments; i++) {
            double angle = 2 * Math.PI * i / segments;
            vb.add(new Point3D(
                    x + radius * Math.cos(angle),
                    y + radius * Math.sin(angle),
                    z + height));
        }

        // naplnit ib
        for (int i = 0; i < segments; i++) {
            int bottom = i;
            int bottomNext = (i + 1) % segments;   // poslední bod s prvním
            int top = i + segments;
            int topNext = bottomNext + segments;

            // hrana spodní podstavy
            ib.add(bottom);
            ib.add(bottomNext);

            // hrana horní podstavy
            ib.add(top);
            ib.add(topNext);

            // svislá hrana
            ib.add(bottom);
            ib.add(top);
        }
    }
}
