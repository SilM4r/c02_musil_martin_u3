package solid;

import transforms.Col;
import transforms.Point3D;

public class Pyramid extends Solid {

    // baseCenter - střed podstavy, size - hrana podstavy, height - výška v ose z
    public Pyramid(Point3D baseCenter, double size, double height) {
        color = new Col(0xff00ff);
        name = "jehlan";

        // polovina hrany podstavy
        double h = size / 2;
        double x = baseCenter.getX();
        double y = baseCenter.getY();
        double z = baseCenter.getZ();

        // naplnit vb
        // podstava
        // v0
        vb.add(new Point3D(x - h, y - h, z));
        // v1
        vb.add(new Point3D(x + h, y - h, z));
        // v2
        vb.add(new Point3D(x + h, y + h, z));
        // v3
        vb.add(new Point3D(x - h, y + h, z));
        // špička
        // v4
        vb.add(new Point3D(x, y, z + height));

        // naplnit ib
        // hrany podstavy
        ib.add(0);
        ib.add(1);

        ib.add(1);
        ib.add(2);

        ib.add(2);
        ib.add(3);

        ib.add(3);
        ib.add(0);

        // boční hrany
        ib.add(0);
        ib.add(4);

        ib.add(1);
        ib.add(4);

        ib.add(2);
        ib.add(4);

        ib.add(3);
        ib.add(4);
    }
}
