package solid;

import transforms.Col;
import transforms.Cubic;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;

// kubika ze 4 řídicích bodů, vykreslená jako lomená čára
public class CubicCurve extends Solid {

    public enum Type {
        // prochází p1 a p4, tečny v nich míří k p2 a od p3
        FERGUSON("Ferguson", Cubic.FERGUSON),
        // sám krajními body neprochází, proto se q1, q4 dopočítají
        COONS("Coons", Cubic.COONS),
        // prochází p1 a p4, p2 a p3 ji přitahují
        BEZIER("Bézier", Cubic.BEZIER);

        private final String label;
        private final Mat4 baseMatrix;

        Type(String label, Mat4 baseMatrix) {
            this.label = label;
            this.baseMatrix = baseMatrix;
        }

        public String getLabel() {
            return label;
        }
    }

    private static final int DEFAULT_SEGMENTS = 50;

    public CubicCurve(Type type, Point3D p1, Point3D p2, Point3D p3, Point3D p4, Col color) {
        this(type, p1, p2, p3, p4, color, DEFAULT_SEGMENTS);
    }

    public CubicCurve(Type type, Point3D p1, Point3D p2, Point3D p3, Point3D p4, Col color, int segments) {
        this.color = color;
        this.name = type.getLabel();

        Cubic cubic;
        if (type == Type.FERGUSON) {
            Point3D tangent1 = new Point3D(p2.ignoreW().sub(p1.ignoreW()));
            Point3D tangent2 = new Point3D(p4.ignoreW().sub(p3.ignoreW()));
            cubic = new Cubic(type.baseMatrix, p1, p4, tangent1, tangent2);
        } else if (type == Type.COONS) {
            // Coons začíná v (q1 + 4·q2 + q3) / 6 a končí v (q2 + 4·q3 + q4) / 6
            // krajní body q1, q4 dopočítat tak, aby začínal v p1 a končil v p4
            Vec3D q1 = p1.ignoreW().mul(6).sub(p2.ignoreW().mul(4)).sub(p3.ignoreW());
            Vec3D q4 = p4.ignoreW().mul(6).sub(p2.ignoreW()).sub(p3.ignoreW().mul(4));
            cubic = new Cubic(type.baseMatrix, new Point3D(q1), p2, p3, new Point3D(q4));
        } else {
            cubic = new Cubic(type.baseMatrix, p1, p2, p3, p4);
        }

        for (int i = 0; i <= segments; i++) {
            double t = i / (double) segments;
            vb.add(cubic.compute(t));
        }

        for (int i = 0; i < segments; i++) {
            ib.add(i);
            ib.add(i + 1);
        }
    }
}
