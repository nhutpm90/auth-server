package com.ilogic.microservices.auth.util;


import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.util.EnumMap;
import java.util.Map;

import javax.imageio.ImageIO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.Code128Writer;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.ilogic.microservices.auth.model.asset.Colors;

/**
 * QRCode/Barcode utility
 *
 */
public class CodeUtil {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(CodeUtil.class);
	
	// http://www.bardecode.com/en1/minimum-width-and-height-for-barcodes-in-images/
	protected static final int BARCODE_WIDTH = 300;
	protected static final int BARCODE_HEIGHT = 100;
	// https://scanova.io/blog/blog/2015/02/20/qr-code-minimum-size/
	protected static final int QRCODE_SIZE = 300;
	
	public static void generateBarcode(String text, OutputStream os) {
		try {
			BitMatrix byteMatrix = new Code128Writer().encode(text,
					BarcodeFormat.CODE_128, BARCODE_WIDTH, BARCODE_HEIGHT);
			MatrixToImageWriter.writeToStream(byteMatrix, AuthConstant.IMG_TYPE,
					os);
		} catch (WriterException e1) {
			logger.error("Failed to generate barcode", e1);
		} catch (IOException e2) {
			logger.error("Failed to write barcode", e2);
		}
	}

	public static void generateQRCode(String text, OutputStream os, BufferedImage logo){
		try {
			Map<EncodeHintType, Object> hints = new EnumMap<EncodeHintType, Object>(
					EncodeHintType.class);
			hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
			hints.put(EncodeHintType.MARGIN, 1); // default = 4 
			hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);

			BitMatrix byteMatrix = new QRCodeWriter().encode(text,
					BarcodeFormat.QR_CODE, QRCODE_SIZE, QRCODE_SIZE, hints);
			if (logo != null) {
				generateLogo(logo, byteMatrix, os);
			} else {
				MatrixToImageWriter.writeToStream(byteMatrix, AuthConstant.IMG_TYPE,
						os);
			}
		} catch (WriterException e1) {
			logger.error("Failed to generate QRCode", e1);
		} catch (IOException e2) {
			logger.error("Failed to write QRCode", e2);
		}
	}

	private static MatrixToImageConfig getMatrixConfig() {
		return new MatrixToImageConfig(Colors.BLACK.getArgb(),
				Colors.WHITE.getArgb());
	}
	
	private static void generateLogo(BufferedImage logo, BitMatrix BitMatrix, OutputStream os) throws IOException {
		//logger.info("Rendering logo on QRCode ...");
		// Load QR image
        BufferedImage qrImage = MatrixToImageWriter.toBufferedImage(BitMatrix, 
        		getMatrixConfig());

		// Calculate the delta height and width between QR code and logo
		int deltaHeight = qrImage.getHeight() - logo.getHeight();
		int deltaWidth = qrImage.getWidth() - logo.getWidth();

		// Initialize combined image
		BufferedImage combined = new BufferedImage(qrImage.getHeight(),
				qrImage.getWidth(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = (Graphics2D) combined.getGraphics();

		// Write QR code to new image at position 0/0
		g.drawImage(qrImage, 0, 0, null);
		g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
				1f));

		// Write logo into combine image at position (deltaWidth / 2) and
		// (deltaHeight / 2). Background: Left/Right and Top/Bottom must be
		// the same space for the logo to be centered
		g.drawImage(logo, (int) Math.round(deltaWidth / 2),
				(int) Math.round(deltaHeight / 2), null);

		// Write combined image as PNG to OutputStream
		ImageIO.write(combined, AuthConstant.IMG_TYPE, os);
		
	}
}
