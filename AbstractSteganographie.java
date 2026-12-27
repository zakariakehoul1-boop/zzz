

import java.awt.image.BufferedImage;

public abstract class AbstractSteganographie{


    protected String signature;
    protected int headerSize;
    protected SteganographieValidator validator;

    // Constructeur
    public AbstractSteganographie(String signature, int headerSize,
                                 SteganographieValidator validator) {
        this.signature = signature;
        this.headerSize = headerSize;
        this.validator = validator;
    }

 
   
protected int readChannel(BufferedImage image, int x, int y) {
    int pixel = image.getRGB(x, y);
    return (pixel >>> 24) & 0xFF;
}

protected void writeChannel(BufferedImage image, int x, int y, int value) {
    int pixel = image.getRGB(x, y);

    int newPixel = (pixel & 0x00FFFFFF)
            | ((value & 0xFF) << 24);

    image.setRGB(x, y, newPixel);
}

protected byte readByte(BufferedImage image, int pixelIndex) {

    int value = 0;

    for (int i = 0; i < 4; i++) {

        int x = pixelIndex % image.getWidth();
        int y = pixelIndex / image.getWidth();

        int alpha = readChannel(image, x, y);

        int bits = alpha & 0b11;

        value = (value << 2) | bits;

        pixelIndex++;
    }

    return (byte) value;
}
protected void writeByte(BufferedImage image, int pixelIndex, byte value) {

    int b = value & 0xFF;

    for (int shift = 6; shift >= 0; shift -= 2) {

        int bits = (b >>> shift) & 0b11;

        int x = pixelIndex % image.getWidth();
        int y = pixelIndex / image.getWidth();

        int alpha = readChannel(image, x, y);

       int newAlpha = alpha - (alpha % 4) + bits;

        writeChannel(image, x, y, newAlpha);

        pixelIndex++;
    }
}


}
