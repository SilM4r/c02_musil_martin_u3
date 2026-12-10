package solid;

import transforms.Col;
import transforms.Point3D;

public class Cube extends Solid {

    public Cube() {
        color = new Col(0xffff00);

        // naplnit vb
        // spodní podstava
        // v0
        vb.add(new Point3D(0, 0, 0));
        // v1
        vb.add(new Point3D(0.5, 0, 0));
        // v2
        vb.add(new Point3D(0.5, 0.5, 0));
        // v3
        vb.add(new Point3D(0, 0.5, 0));
        // horní podstava
        // v4
        vb.add(new Point3D(0, 0, 0.5));
        // v5
        vb.add(new Point3D(0.5, 0, 0.5));
        // v6
        vb.add(new Point3D(0.5, 0.5, 0.5));
        // v7
        vb.add(new Point3D(0, 0.5, 0.5));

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
