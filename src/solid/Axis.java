package solid;

import transforms.Col;
import transforms.Point3D;

// osa scény - úsečka z počátku do bodu end
public class Axis extends Solid {

    public Axis(Point3D end, Col color) {
        this.color = color;
        this.name = "osa";

        vb.add(new Point3D(0, 0, 0));
        vb.add(end);

        ib.add(0);
        ib.add(1);
    }
}
