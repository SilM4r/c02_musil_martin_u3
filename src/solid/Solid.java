package solid;

import transforms.*;

import java.util.ArrayList;
import java.util.List;

public abstract class Solid {
    protected List<Point3D> vb = new ArrayList<>();
    protected List<Integer> ib = new ArrayList<>();

    protected Col color = new Col(0xffffff);

    protected Mat4 model = new Mat4Identity();

    // název tělesa
    protected String name = "těleso";

    public List<Point3D> getVb() {
        return vb;
    }

    public List<Integer> getIb() {
        return ib;
    }

    public Col getColor() {
        return color;
    }

    public String getName() {
        return name;
    }

    // vrací this, jde řetězit: new Cube(...).setName(...)
    public Solid setName(String name) {
        this.name = name;
        return this;
    }

    public Solid setColor(Col color) {
        this.color = color;
        return this;
    }

    public Mat4 getModel() {
        return model;
    }

    public void setModel(Mat4 model) {
        this.model = model;
    }

    // transformace - přidá se doprava, provede se po dosavadních
    public void transform(Mat4 transformation) {
        model = model.mul(transformation);
    }

    // transformace kolem středu tělesa (střed do počátku, transformace, střed zpět)
    public void transformAroundCenter(Mat4 transformation) {
        Point3D c = getCenter();
        transform(new Mat4Transl(-c.getX(), -c.getY(), -c.getZ())
                .mul(transformation)
                .mul(new Mat4Transl(c.getX(), c.getY(), c.getZ())));
    }

    public void translate(Vec3D delta) {
        transform(new Mat4Transl(delta));
    }

    public void rotateX(double angle) {
        transformAroundCenter(new Mat4RotX(angle));
    }

    public void rotateY(double angle) {
        transformAroundCenter(new Mat4RotY(angle));
    }

    public void rotateZ(double angle) {
        transformAroundCenter(new Mat4RotZ(angle));
    }

    // factor > 1 zvětší, < 1 zmenší
    public void scale(double factor) {
        transformAroundCenter(new Mat4Scale(factor));
    }

    // střed obalového kvádru ve světových souřadnicích
    public Point3D getCenter() {
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, minZ = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (Point3D p : vb) {
            minX = Math.min(minX, p.getX());
            minY = Math.min(minY, p.getY());
            minZ = Math.min(minZ, p.getZ());
            maxX = Math.max(maxX, p.getX());
            maxY = Math.max(maxY, p.getY());
            maxZ = Math.max(maxZ, p.getZ());
        }
        Point3D localCenter = new Point3D((minX + maxX) / 2, (minY + maxY) / 2, (minZ + maxZ) / 2);
        return localCenter.mul(model);
    }
}
