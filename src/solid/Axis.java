package solid;

import transforms.Col;
import transforms.Point3D;

/**
 * Osa souřadnicového systému scény - úsečka z počátku do zadaného bodu.
 */
public class Axis extends Solid {

    public Axis(Point3D end, Col color) {
        this.color = color;

        vb.add(new Point3D(0, 0, 0));
        vb.add(end);

        ib.add(0);
        ib.add(1);
    }
}
