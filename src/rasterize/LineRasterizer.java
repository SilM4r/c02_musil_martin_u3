package rasterize;

import raster.Raster;
import transforms.Col;

public abstract class LineRasterizer {
    protected Raster raster;
    protected Col color = new Col(0xffffff);

    public LineRasterizer(Raster raster) {
        this.raster = raster;
    }

    public void setColor(Col color) {
        this.color = color;
    }

    public void rasterize(int x1, int y1, int x2, int y2) {
        System.out.println("rasterize předek");
    }
}
