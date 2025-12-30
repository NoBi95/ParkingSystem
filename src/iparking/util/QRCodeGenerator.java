package iparking.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.FileSystems;
import java.nio.file.Path;

import javax.imageio.ImageIO;

public class QRCodeGenerator {

    private static final String BASE_FOLDER = "C:\\QRCodes";

    // ✔ Build unique QR filename for a user
    public static String buildQRFilePath(String ownerName, int index) {
        File folder = new File(BASE_FOLDER);
        if (!folder.exists()) folder.mkdirs();

        String safe = ownerName.trim().replaceAll("\\s+", "_");

        // ✔ first vehicle → Lumen_QR.png  
        // ✔ second → Lumen_QR1.png  
        String fileName = (index == 0)
                ? safe + "_QR.png"
                : safe + "_QR" + index + ".png";

        return BASE_FOLDER + "\\" + fileName;
    }

    /**
     * ✔ Generate QR code and save to EXACT filePath (NO rebuilding)
     */
    public static byte[] generateQR(String vehicleID, String filePath) {
        try {
            // Folder safety
            File file = new File(filePath);
            if (!file.getParentFile().exists())
                file.getParentFile().mkdirs();

            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(vehicleID, BarcodeFormat.QR_CODE, 300, 300);

            Path path = FileSystems.getDefault().getPath(filePath);
            MatrixToImageWriter.writeToPath(matrix, "PNG", path);

            // Convert to byte array
            BufferedImage img = MatrixToImageWriter.toBufferedImage(matrix);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(img, "PNG", baos);

            return baos.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
