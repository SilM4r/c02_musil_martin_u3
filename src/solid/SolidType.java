package solid;

import transforms.Point3D;

import java.util.List;

/**
 * Typy těles, která jde vytvořit z bočního panelu.
 * Každý typ si určuje, jaké parametry má (panel podle nich vytvoří vstupní pole),
 * a jak se z nich těleso vytvoří.
 * Nový typ = nová položka s parametry a metodou create.
 */
public enum SolidType {
    CUBE("krychle", "Střed", List.of(
            new Param("Hrana", 0.5, 0.05, 0.1, false))) {
        @Override
        public Solid create(Point3D center, double[] p) {
            return new Cube(center, p[0]);
        }
    },
    PYRAMID("jehlan", "Střed podstavy", List.of(
            new Param("Hrana podstavy", 0.5, 0.05, 0.1, false),
            new Param("Výška", 0.6, 0.05, 0.1, false))) {
        @Override
        public Solid create(Point3D center, double[] p) {
            return new Pyramid(center, p[0], p[1]);
        }
    },
    CONE("kužel", "Střed podstavy", List.of(
            new Param("Poloměr", 0.25, 0.05, 0.05, false),
            new Param("Výška", 0.6, 0.05, 0.1, false),
            new Param("Segmenty", 16, 3, 1, true))) {
        @Override
        public Solid create(Point3D center, double[] p) {
            return new Cone(center, p[0], p[1], (int) p[2]);
        }
    },
    CYLINDER("válec", "Střed podstavy", List.of(
            new Param("Poloměr", 0.25, 0.05, 0.05, false),
            new Param("Výška", 0.6, 0.05, 0.1, false),
            new Param("Segmenty", 16, 3, 1, true))) {
        @Override
        public Solid create(Point3D center, double[] p) {
            return new Cylinder(center, p[0], p[1], (int) p[2]);
        }
    },
    SPHERE("koule", "Střed", List.of(
            new Param("Poloměr", 0.3, 0.05, 0.05, false),
            new Param("Poledníky", 16, 3, 1, true),
            new Param("Pásy", 8, 2, 1, true))) {
        @Override
        public Solid create(Point3D center, double[] p) {
            return new Sphere(center, p[0], (int) p[1], (int) p[2]);
        }
    };

    /**
     * Popis jednoho parametru tělesa pro vstupní pole v panelu.
     *
     * @param label        popisek pole
     * @param defaultValue výchozí hodnota
     * @param min          nejmenší povolená hodnota
     * @param step         krok šipek u pole
     * @param integer      true = jen celá čísla (např. počet segmentů)
     */
    public record Param(String label, double defaultValue, double min, double step, boolean integer) {
    }

    private final String label;
    private final String centerLabel;
    private final List<Param> params;

    SolidType(String label, String centerLabel, List<Param> params) {
        this.label = label;
        this.centerLabel = centerLabel;
        this.params = params;
    }

    /**
     * Vytvoří těleso tohoto typu.
     *
     * @param center bod, kolem kterého se těleso vytvoří (význam viz getCenterLabel)
     * @param p      hodnoty parametrů ve stejném pořadí jako getParams()
     */
    public abstract Solid create(Point3D center, double[] p);

    public String getLabel() {
        return label;
    }

    /** Co znamená zadaný bod - střed tělesa, nebo střed podstavy. */
    public String getCenterLabel() {
        return centerLabel;
    }

    public List<Param> getParams() {
        return params;
    }

    // zobrazí se v rozbalovacím seznamu
    @Override
    public String toString() {
        return label;
    }
}
