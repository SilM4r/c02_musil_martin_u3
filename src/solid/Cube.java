package solid;

import transforms.Col;
import transforms.Point3D;

public class Cube extends Solid {

    // center - střed, size - délka hrany
    public Cube(Point3D center, double size) {
        color = new Col(0xffff00);
        name = "krychle";

        // polovina hrany
        double h = size / 2;
        double x = center.getX();
        double y = center.getY();
        double z = center.getZ();

        // naplnit vb
        // spodní podstava
        // v0
        vb.add(new Point3D(x - h, y - h, z - h));
        // v1
        vb.add(new Point3D(x + h, y - h, z - h));
        // v2
        vb.add(new Point3D(x + h, y + h, z - h));
        // v3
        vb.add(new Point3D(x - h, y + h, z - h));
        // horní podstava
        // v4
        vb.add(new Point3D(x - h, y - h, z + h));
        // v5
        vb.add(new Point3D(x + h, y - h, z + h));
        // v6
        vb.add(new Point3D(x + h, y + h, z + h));
        // v7
        vb.add(new Point3D(x - h, y + h, z + h));

        // naplnit ib
        // spodní hrany
        ib.add(0);
        ib.add(1);

        ib.add(1);
        ib.add(2);

        ib.add(2);
        ib.add(3);

        ib.add(3);
        ib.add(0);

        // horní hrany
        ib.add(4);
        ib.add(5);

        ib.add(5);
        ib.add(6);

        ib.add(6);
        ib.add(7);

        ib.add(7);
        ib.add(4);

        // svislé hrany
        ib.add(0);
        ib.add(4);

        ib.add(1);
        ib.add(5);

        ib.add(2);
        ib.add(6);

        ib.add(3);
        ib.add(7);
    }
}
