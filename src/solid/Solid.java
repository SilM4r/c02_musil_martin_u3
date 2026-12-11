package solid;

import transforms.*;

import java.util.ArrayList;
import java.util.List;

public abstract class Solid {
    protected List<Point3D> vb = new ArrayList<>();
    protected List<Integer> ib = new ArrayList<>();

    protected Col color = new Col(0xffffff);

    protected Mat4 model = new Mat4Identity();

    // název tělesa, např. pro výpis vybraného tělesa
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

    /** Vlastní název tělesa, např. „malá krychle“. Vrací this, aby šlo psát new Cube(...).setName(...). */
    public Solid setName(String name) {
        this.name = name;
        return this;
    }

    /** Vlastní barva tělesa. Vrací this, aby šlo psát new Cube(...).setColor(...). */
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

    // ---------------------------------------------------------------
    // Transformace tělesa
    // Všechny jdou přes transform() / transformAroundCenter(), takže nová
    // transformace (zvětšení, otočení kolem Y, ...) je jen další krátká metoda.
    // ---------------------------------------------------------------

    /**
     * Přidá k tělesu transformaci ve světových souřadnicích.
     * Body se násobí zleva (p * M), takže nová matice se přidává doprava
     * a provede se až po všech dosavadních transformacích.
     */
    public void transform(Mat4 transformation) {
        model = model.mul(transformation);
    }

    /**
     * Přidá transformaci provedenou vzhledem ke středu tělesa:
     * střed posune do počátku, provede transformaci a střed vrátí zpět.
     * Těleso se tak např. otáčí na místě, ne kolem počátku scény.
     */
    public void transformAroundCenter(Mat4 transformation) {
        Point3D c = getCenter();
        transform(new Mat4Transl(-c.getX(), -c.getY(), -c.getZ())
                .mul(transformation)
                .mul(new Mat4Transl(c.getX(), c.getY(), c.getZ())));
    }

    /** Posune těleso o zadaný vektor. */
    public void translate(Vec3D delta) {
        transform(new Mat4Transl(delta));
    }

    /** Otočí těleso kolem osy X procházející jeho středem. */
    public void rotateX(double angle) {
        transformAroundCenter(new Mat4RotX(angle));
    }

    /** Otočí těleso kolem osy Z procházející jeho středem. */
    public void rotateZ(double angle) {
        transformAroundCenter(new Mat4RotZ(angle));
    }

    /**
     * Střed tělesa ve světových souřadnicích:
     * střed obalového kvádru vrcholů, posunutý aktuální modelovací maticí.
     */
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
