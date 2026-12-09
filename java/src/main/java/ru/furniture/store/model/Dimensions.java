package ru.furniture.store.model;

/** Габариты товара, мм. Неизменяемый объект-значение. */
public record Dimensions(int width, int depth, int height) {

    public Dimensions {
        if (width <= 0 || depth <= 0 || height <= 0) {
            throw new IllegalArgumentException("Габариты должны быть положительными");
        }
    }

    /** Размер по указанному измерению. */
    public int get(Dimension dimension) {
        return switch (dimension) {
            case WIDTH -> width;
            case DEPTH -> depth;
            case HEIGHT -> height;
        };
    }

    @Override
    public String toString() {
        return width + "×" + depth + "×" + height;
    }

    /** Измерения товара. */
    public enum Dimension {
        WIDTH("ширина"), DEPTH("глубина"), HEIGHT("высота");

        private final String title;

        Dimension(String title) {
            this.title = title;
        }

        public String title() {
            return title;
        }
    }
}
