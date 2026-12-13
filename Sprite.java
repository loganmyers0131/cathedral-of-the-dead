import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import javax.imageio.ImageIO;

public class Sprite {
    private Image image;
    private Color color;
    private int width;
    private int height;

    /** Creates a solid-colored rectangular sprite. */
    public Sprite(Color color, int width, int height) {
        this.color = color;
        this.width = width;
        this.height = height;
    }

    /** Creates an image-based sprite, drawn at the image's natural size. */
    public Sprite(Image image) {
        this.image = image;
    }

    /** Creates an image-based sprite scaled to a given logical size. */
    public Sprite(Image image, int width, int height) {
        this.image = image;
        this.width = width;
        this.height = height;
    }

    // Getters / setters
    public Image getImage() { return image; }
    public Color getColor() { return color; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setSize(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public void draw(Graphics2D g2, Vector2 pos) {
        int x = (int) Math.round(pos.x());
        int y = (int) Math.round(pos.y());
        if (image != null) {
            int w = width > 0 ? width : image.getWidth(null);
            int h = height > 0 ? height : image.getHeight(null);
            if (w > 0 && h > 0) g2.drawImage(image, x, y, w, h, null);
        } else if (color != null) {
            g2.setColor(color);
            g2.fillRect(x, y, width, height);
        }
    }

    public static Sprite load(String resourcePath) {
        try (InputStream in = Sprite.class.getResourceAsStream(resourcePath)) {
            if (in == null) throw new IllegalArgumentException("Missing resource: " + resourcePath);
            return new Sprite(ImageIO.read(in));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static Sprite[] loadFrames(String resourcePath, int frameWidth) {
        BufferedImage sheet = (BufferedImage) load(resourcePath).getImage();
        if (sheet.getWidth() % frameWidth != 0)
            throw new IllegalArgumentException(resourcePath + ": width " + sheet.getWidth()
                + " is not a multiple of the frame width " + frameWidth);
        int count = sheet.getWidth() / frameWidth;
        Sprite[] frames = new Sprite[count];
        for (int i = 0; i < count; i++) {
            frames[i] = new Sprite(sheet.getSubimage(i * frameWidth, 0, frameWidth, sheet.getHeight()));
        }
        return frames;
    }

    public Sprite flipped() {
        if (image == null) return this;   // a plain colored rectangle looks the same flipped
        int w = image.getWidth(null);
        int h = image.getHeight(null);
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(image, w, 0, -w, h, null);   // a negative width draws the image mirrored
        g.dispose();
        return width > 0 ? new Sprite(out, width, height) : new Sprite(out);
    }

    public Sprite scaled(int factor) {
        if (image == null) return new Sprite(color, width * factor, height * factor);
        int w = width > 0 ? width : image.getWidth(null);
        int h = height > 0 ? height : image.getHeight(null);
        return new Sprite(image, w * factor, h * factor);
    }
}
