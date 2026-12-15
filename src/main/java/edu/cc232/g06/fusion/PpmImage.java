package edu.cc232.g06.fusion;

public class PpmImage {
    public int width;
    public int height;

    ImagePlane redPlane;
    ImagePlane greenPlane;
    ImagePlane bluePlane;

    public enum Plane {
        RED,
        GREEN,
        BLUE
    }

    public class ImagePlane {
        short[] data;

        private ImagePlane(int width, int height) {
            data = new short[width * height];
        }

        public short getPixel(int i, int j) {
            return data[i * width + j];
        }

        public void setPixel(int i, int j, short value) {
            data[i * width + j] = value;
        }
    }

    public PpmImage(int width, int height) {
        this.width = width;
        this.height = height;

        redPlane = new ImagePlane(width, height);
        greenPlane = new ImagePlane(width, height);
        bluePlane = new ImagePlane(width, height);
    }

    public ImagePlane getPlane(Plane plane) {
        return switch (plane) {
            case RED -> redPlane;
            case GREEN -> greenPlane;
            case BLUE -> bluePlane;
        };
    }
}
