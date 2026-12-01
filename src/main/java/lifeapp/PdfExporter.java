package lifeapp;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Snima tekstualni pregled u PDF bez dodatnih biblioteka. Svaka stranica se iscrta
 * kao slika (zbog slova č, ć, š) i ubaci u jednostavnu PDF strukturu.
 */
public final class PdfExporter {
    private static final int WIDTH = 1240;
    private static final int HEIGHT = 1754;
    private static final int LINES_PER_PAGE = 56;
    private static final int CHARS_PER_LINE = 80;

    private PdfExporter() { }

    public static void export(String title, String text, Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        for (String line : text.replace("\r", "").split("\n", -1)) {
            while (line.length() > CHARS_PER_LINE) {
                lines.add(line.substring(0, CHARS_PER_LINE));
                line = line.substring(CHARS_PER_LINE);
            }
            lines.add(line);
        }
        List<byte[]> pages = new ArrayList<>();
        for (int i = 0; i < lines.size(); i += LINES_PER_PAGE) {
            pages.add(render(title, lines.subList(i, Math.min(lines.size(), i + LINES_PER_PAGE))));
        }
        Files.write(file, build(pages));
    }

    private static byte[] render(String title, List<String> lines) throws IOException {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(Color.BLACK);
        g.setFont(new Font(Font.SERIF, Font.BOLD, 38));
        g.drawString(title, 90, 120);
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 21));
        int y = 190;
        for (String line : lines) {
            g.drawString(line, 90, y);
            y += 27;
        }
        g.dispose();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", out);
        return out.toByteArray();
    }

    private static byte[] build(List<byte[]> pages) throws IOException {
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        write(pdf, "%PDF-1.4\n");
        object(pdf, offsets, "<< /Type /Catalog /Pages 2 0 R >>");
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < pages.size(); i++) kids.append(3 + i * 3).append(" 0 R ");
        object(pdf, offsets, "<< /Type /Pages /Count " + pages.size() + " /Kids [" + kids + "] >>");
        for (int i = 0; i < pages.size(); i++) {
            int page = 3 + i * 3;
            object(pdf, offsets, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents " + (page + 1)
                    + " 0 R /Resources << /XObject << /Im " + (page + 2) + " 0 R >> >> >>");
            String draw = "q 595 0 0 842 0 0 cm /Im Do Q";
            object(pdf, offsets, "<< /Length " + draw.length() + " >>\nstream\n" + draw + "\nendstream");
            offsets.add(pdf.size());
            write(pdf, (page + 2) + " 0 obj\n<< /Type /XObject /Subtype /Image /Width " + WIDTH + " /Height " + HEIGHT
                    + " /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length "
                    + pages.get(i).length + " >>\nstream\n");
            pdf.write(pages.get(i));
            write(pdf, "\nendstream\nendobj\n");
        }
        int xref = pdf.size();
        write(pdf, "xref\n0 " + (offsets.size() + 1) + "\n0000000000 65535 f \n");
        for (int offset : offsets) write(pdf, String.format("%010d 00000 n \n", offset));
        write(pdf, "trailer\n<< /Size " + (offsets.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF\n");
        return pdf.toByteArray();
    }

    private static void object(ByteArrayOutputStream pdf, List<Integer> offsets, String body) throws IOException {
        offsets.add(pdf.size());
        write(pdf, offsets.size() + " 0 obj\n" + body + "\nendobj\n");
    }

    private static void write(ByteArrayOutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.US_ASCII));
    }
}
