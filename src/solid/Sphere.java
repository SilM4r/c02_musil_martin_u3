package solid;

import transforms.Col;
import transforms.Point3D;

public class Sphere extends Solid {

    private static final int DEFAULT_SEGMENTS = 16;
    private static final int DEFAULT_STACKS = 8;

    // 16 poledníků, 8 pásů
    public Sphere(Point3D center, double radius) {
        this(center, radius, DEFAULT_SEGMENTS, DEFAULT_STACKS);
    }

    // segments - počet poledníků, stacks - počet pásů mezi póly
    public Sphere(Point3D center, double radius, int segments, int stacks) {
        color = new Col(0xff6699);
        name = "koule";

        double x = center.getX();
        double y = center.getY();
        double z = center.getZ();

        // naplnit vb
        // severní pól
        int northPole = 0;
        vb.add(new Point3D(x, y, z + radius));

        // rovnoběžky shora dolů, theta od severního pólu
        for (int s = 1; s < stacks; s++) {
            double theta = Math.PI * s / stacks;
            double ringRadius = radius * Math.sin(theta);   // poloměr rovnoběžky
            double ringZ = z + radius * Math.cos(theta);    // výška rovnoběžky

            for (int i = 0; i < segments; i++) {
                double phi = 2 * Math.PI * i / segments;
                vb.add(new Point3D(
                        x + ringRadius * Math.cos(phi),
                        y + ringRadius * Math.sin(phi),
                        ringZ));
            }
        }

        // jižní pól
        int southPole = vb.size();
        vb.add(new Point3D(x, y, z - radius));

        // naplnit ib
        int rings = stacks - 1;
        for (int r = 0; r < rings; r++) {
            // první bod rovnoběžky (index 0 je severní pól)
            int ringStart = 1 + r * segments;

            for (int i = 0; i < segments; i++) {
                int current = ringStart + i;
                int next = ringStart + (i + 1) % segments;   // poslední bod s prvním

                // rovnoběžka
                ib.add(current);
                ib.add(next);

                // poledník dolů (k další rovnoběžce nebo jižnímu pólu)
                ib.add(current);
                ib.add(r < rings - 1 ? current + segments : southPole);

                // nejvyšší rovnoběžka se severním pólem
                if (r == 0) {
                    ib.add(northPole);
                    ib.add(current);
                }
            }
        }
    }
}
