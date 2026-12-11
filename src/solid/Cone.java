package solid;

import transforms.Col;
import transforms.Point3D;

public class Cone extends Solid {

    private static final int DEFAULT_SEGMENTS = 16;

    // baseCenter - střed podstavy, height - výška v ose z
    public Cone(Point3D baseCenter, double radius, double height) {
        this(baseCenter, radius, height, DEFAULT_SEGMENTS);
    }

    // segments - počet úseček kružnice podstavy
    public Cone(Point3D baseCenter, double radius, double height, int segments) {
        color = new Col(0x00ffff);
        name = "kužel";

        double x = baseCenter.getX();
        double y = baseCenter.getY();
        double z = baseCenter.getZ();

        // naplnit vb
        // podstava
        for (int i = 0; i < segments; i++) {
            double angle = 2 * Math.PI * i / segments;
            vb.add(new Point3D(
                    x + radius * Math.cos(angle),
                    y + radius * Math.sin(angle),
                    z));
        }
        // špička
        int apex = segments;
        vb.add(new Point3D(x, y, z + height));

        // naplnit ib
        for (int i = 0; i < segments; i++) {
            // hrana podstavy (poslední bod s prvním)
            ib.add(i);
            ib.add((i + 1) % segments);

            // boční hrana
            ib.add(i);
            ib.add(apex);
        }
    }
}
