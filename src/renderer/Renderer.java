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

    /** Vykreslí těleso zadanou barvou místo jeho vlastní (např. pro zvýraznění). */
    public void render(Solid solid, Col color) {
        lineRasterizer.setColor(color);

        // MVP
        Mat4 mvp = solid.getModel().mul(view).mul(proj);

        for(int i = 0; i < solid.getIb().size() - 1; i += 2) {
            int indexA = solid.getIb().get(i);
            int indexB = solid.getIb().get(i + 1);

            Point3D pA = solid.getVb().get(indexA).mul(mvp);
            Point3D pB = solid.getVb().get(indexB).mul(mvp);

            // ořezání
            if (!isInViewVolume(pA) || !isInViewVolume(pB))
                continue;

            // dehomogenizace
            Vec3D vA = pA.mul( 1 / pA.getW()).ignoreW();
            Vec3D vB = pB.mul( 1 / pB.getW()).ignoreW();

            // transformace do okna obrazovky
            vA = toScreen(vA);
            vB = toScreen(vB);

            // rasterizace
            lineRasterizer.rasterize(
                    (int) Math.round(vA.getX()),
                    (int) Math.round(vA.getY()),
                    (int) Math.round(vB.getX()),
                    (int) Math.round(vB.getY())
            );
        }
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
