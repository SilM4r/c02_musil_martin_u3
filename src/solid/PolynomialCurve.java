package solid;

import transforms.Col;
import transforms.Point3D;

// parametrická křivka - v každé ose jiná mocnina t, takže neleží v rovině
public class PolynomialCurve extends Solid {

    public PolynomialCurve() {
        color = new Col(0xaa66ff);
        name = "křivka t, t², t³";

        int n = 50;

        // naplnit vb - t od -1 do 1
        for (int i = 0; i <= n; i++) {
            double t = -1 + 2 * i / (double) n;

            double x = 2.5 + 0.5 * t;
            double y = 3 + 0.5 * t * t;
            double z = 0.5 + 0.5 * t * t * t;

            vb.add(new Point3D(x, y, z));
        }

        // naplnit ib - spojit sousední body
        for (int i = 0; i < vb.size() - 1; i++) {
            ib.add(i);
            ib.add(i + 1);
        }
    }
}
