package renderer;

import rasterize.LineRasterizer;
import solid.Solid;
import transforms.Col;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;

public class Renderer {
    private int width, height;
    private LineRasterizer lineRasterizer;

    private Mat4 view, proj;

    public Renderer(int width, int height, LineRasterizer lineRasterizer, Mat4 view, Mat4 proj) {
        this.width = width;
        this.height = height;
        this.lineRasterizer = lineRasterizer;
        this.view = view;
        this.proj = proj;
    }


    public void render(Solid solid) {
        render(solid, solid.getColor());
    }

    // vykreslení jinou barvou (zvýraznění)
    public void render(Solid solid, Col color) {
        lineRasterizer.setColor(color);

        // MVP
        Mat4 mvp = solid.getModel().mul(view).mul(proj);

        for(int i = 0; i < solid.getIb().size() - 1; i += 2) {
            Vec3D[] edge = projectEdge(solid, i, mvp);
            if (edge == null)
                continue;

            // rasterizace
            lineRasterizer.rasterize(
                    (int) Math.round(edge[0].getX()),
                    (int) Math.round(edge[0].getY()),
                    (int) Math.round(edge[1].getX()),
                    (int) Math.round(edge[1].getY())
            );
        }
    }

    // vzdálenost bodu (x, y) v okně od nejbližší viditelné hrany tělesa, v pixelech
    public double distanceToSolid(Solid solid, int x, int y) {
        Mat4 mvp = solid.getModel().mul(view).mul(proj);

        double minDistance = Double.MAX_VALUE;
        for (int i = 0; i < solid.getIb().size() - 1; i += 2) {
            Vec3D[] edge = projectEdge(solid, i, mvp);
            if (edge == null)
                continue;

            double distance = distanceToSegment(x, y, edge[0], edge[1]);
            if (distance < minDistance)
                minDistance = distance;
        }
        return minDistance;
    }

    // hrana z ib[i], ib[i + 1] v souřadnicích okna, null = ořezaná
    private Vec3D[] projectEdge(Solid solid, int i, Mat4 mvp) {
        int indexA = solid.getIb().get(i);
        int indexB = solid.getIb().get(i + 1);

        Point3D pA = solid.getVb().get(indexA).mul(mvp);
        Point3D pB = solid.getVb().get(indexB).mul(mvp);

        // ořezání
        if (!isInViewVolume(pA) || !isInViewVolume(pB))
            return null;

        // dehomogenizace
        Vec3D vA = pA.mul( 1 / pA.getW()).ignoreW();
        Vec3D vB = pB.mul( 1 / pB.getW()).ignoreW();

        // transformace do okna obrazovky
        return new Vec3D[]{toScreen(vA), toScreen(vB)};
    }

    // vzdálenost bodu od úsečky AB v rovině okna
    private double distanceToSegment(int x, int y, Vec3D a, Vec3D b) {
        double dx = b.getX() - a.getX();
        double dy = b.getY() - a.getY();
        double lengthSq = dx * dx + dy * dy;

        // poloha nejbližšího bodu na úsečce (0 = A, 1 = B)
        double t = 0;
        if (lengthSq > 0)
            t = ((x - a.getX()) * dx + (y - a.getY()) * dy) / lengthSq;
        t = Math.max(0, Math.min(1, t));

        double nearestX = a.getX() + t * dx;
        double nearestY = a.getY() + t * dy;
        return pythagoras(x - nearestX, y - nearestY);
    }

    private double pythagoras(double a, double b) {
        return Math.sqrt(a * a + b * b);
    }

    private boolean isInViewVolume(Point3D p) {
        double x = p.getX();
        double y = p.getY();
        double z = p.getZ();
        double w = p.getW();

        // levá a pravá stěna objemu
        boolean insideX = -w <= x && x <= w;

        // spodní a horní stěna objemu
        boolean insideY = -w <= y && y <= w;

        // přední a zadní stěna objemu
        boolean insideZ = 0 <= z && z <= w;

        return insideX && insideY && insideZ;
    }

    private Vec3D toScreen(Vec3D v) {
        return v.mul(new Vec3D(1, -1, 1))
                .add(new Vec3D(1, 1, 0))
                .mul(new Vec3D((width - 1) / 2.d, (height - 1) / 2.d, 1));
    }

    public void setView(Mat4 view) {
        this.view = view;
    }

    public void setProj(Mat4 proj) {
        this.proj = proj;
    }
}
