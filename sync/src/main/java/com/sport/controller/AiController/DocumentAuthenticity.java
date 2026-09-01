package com.sport.controller.AiController;

import com.sport.dao.AiDao.AiApiClient;
import com.sport.model.VerificationModel.VerificationModel;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

/**
 * AI-assisted document authenticity screening for the admin verification desk.
 *
 * <p>For every uploaded image (coach ID proof / certificates, partner venue
 * photos) it runs a set of forensic heuristics on the decoded pixels:
 * <ul>
 *   <li>decode integrity (is it a real, readable image?)</li>
 *   <li>minimum dimensions (a document that is too small is suspicious)</li>
 *   <li>visual detail / grayscale entropy (blank, flat or placeholder images)</li>
 *   <li>near-duplicate detection via a perceptual (aHash) fingerprint - e.g. the
 *       same picture uploaded as both ID proof and a certificate</li>
 * </ul>
 * The per-image findings are aggregated into a request-level risk verdict. When
 * an AI key is configured (SPORTSYNC_AI_KEY) the findings are also cross-checked
 * by the language model for a final recommendation; otherwise the deterministic
 * forensic verdict is used, so the feature works fully offline.
 */
public final class DocumentAuthenticity {

    public static final String OK = "VERIFIED";
    public static final String SUSPICIOUS = "SUSPICIOUS";

    private DocumentAuthenticity() {
    }

    /** Result of scanning one image. */
    public static class ImageResult {
        public final String label;
        public final boolean suspicious;
        public final List<String> flags;
        public final String hash;

        ImageResult(String label, boolean suspicious, List<String> flags, String hash) {
            this.label = label;
            this.suspicious = suspicious;
            this.flags = flags;
            this.hash = hash;
        }
    }

    /** Aggregated verdict for a whole verification request. */
    public static class Report {
        public String verdict = OK;          // OK | SUSPICIOUS
        public int riskScore = 0;            // 0..100
        public int imagesScanned = 0;
        public int suspiciousImages = 0;
        public final List<String> findings = new ArrayList<>();
        public final List<ImageResult> imageResults = new ArrayList<>();
        public boolean aiReviewed = false;
        public String aiNote = "";

        public boolean isSuspicious() {
            return SUSPICIOUS.equals(verdict);
        }
    }

    /** All images attached to a request, tagged with their role. */
    private static List<String[]> collectImages(VerificationModel req) {
        List<String[]> images = new ArrayList<>();
        if (req == null) {
            return images;
        }
        if ("COACH".equalsIgnoreCase(req.getType())) {
            if (req.getIdProofImage() != null) {
                images.add(new String[]{"ID proof", req.getIdProofImage()});
            }
            if (req.getCertificates() != null) {
                for (int i = 0; i < req.getCertificates().size(); i++) {
                    images.add(new String[]{"Certificate " + (i + 1), req.getCertificates().get(i)});
                }
            }
        } else {
            List<String> photos = req.getPhotos();
            if (photos != null) {
                for (int i = 0; i < photos.size(); i++) {
                    images.add(new String[]{"Venue photo " + (i + 1), photos.get(i)});
                }
            } else if (req.getImageData() != null) {
                images.add(new String[]{"Venue photo", req.getImageData()});
            }
        }
        return images;
    }

    public static Report scan(VerificationModel req) {
        Report report = new Report();
        List<String[]> images = collectImages(req);
        report.imagesScanned = images.size();

        if (images.isEmpty()) {
            report.verdict = SUSPICIOUS;
            report.riskScore = 90;
            report.findings.add("No supporting images were uploaded - cannot verify identity/listing.");
            report.suspiciousImages = 0;
            return finalize(req, report);
        }

        // Decode + forensics per image.
        List<String> hashes = new ArrayList<>();
        for (String[] entry : images) {
            String label = entry[0];
            String dataUrl = entry[1];
            List<String> flags = new ArrayList<>();
            String hash = null;

            byte[] bytes = decode(dataUrl);
            BufferedImage img = bytes == null ? null : toImage(bytes);

            if (bytes == null || img == null) {
                flags.add("file could not be decoded as a valid image (possible fake/renamed file)");
            } else {
                int w = img.getWidth();
                int h = img.getHeight();

                if (w < 200 || h < 150) {
                    flags.add("resolution very low (" + w + "x" + h + "px) - documents are usually sharper");
                }

                double entropy = grayscaleEntropy(img);
                double blankRatio = blankRatio(img);
                if (entropy < 3.2 || blankRatio > 0.94) {
                    flags.add("image is almost blank / uniform (entropy "
                            + String.format(Locale.ROOT, "%.1f", entropy) + ") - looks like a placeholder");
                }

                hash = perceptualHash(img);
                if (hash != null) {
                    for (String existing : hashes) {
                        if (hamming(hash, existing) <= 6) {
                            flags.add("near-duplicate of another uploaded document (same image reused)");
                            break;
                        }
                    }
                    hashes.add(hash);
                }
            }

            boolean sus = !flags.isEmpty();
            report.imageResults.add(new ImageResult(label, sus, flags, hash));
            if (sus) {
                report.suspiciousImages++;
                report.findings.add(label + ": " + String.join("; ", flags));
            }
        }

        // Deterministic risk score.
        int base = (int) Math.round(100.0 * report.suspiciousImages / Math.max(1, report.imagesScanned));
        // No ID at all for a coach is a hard fail (already handled above).
        report.riskScore = Math.min(100, base);

        if ("COACH".equalsIgnoreCase(req.getType()) && req.getIdProofImage() == null) {
            report.verdict = SUSPICIOUS;
            report.riskScore = Math.max(report.riskScore, 85);
            if (!report.findings.contains("ID proof image missing")) {
                report.findings.add("ID proof image missing");
            }
        }

        report.verdict = report.suspiciousImages > 0 ? SUSPICIOUS : OK;

        return finalize(req, report);
    }

    /** Optionally ask the AI to sanity-check the forensic findings. */
    private static Report finalize(VerificationModel req, Report report) {
        if (AiApiClient.isConfigured()) {
            try {
                StringBuilder prompt = new StringBuilder();
                prompt.append("You authenticate KYC documents for SportSync admin. ");
                prompt.append("Applicant type: ").append(req.getType())
                        .append(", name: ").append(safe(req.getName()))
                        .append(", email: ").append(safe(req.getEmail())).append(". ");
                prompt.append("Forensic image scan flagged: ")
                        .append(report.findings.isEmpty() ? "no issues" : String.join(" | ", report.findings))
                        .append(". ");
                prompt.append("Reply in EXACTLY one line as VERDICT:OK or VERDICT:SUSPICIOUS, then one short reason.");
                String reply = AiApiClient.ask(prompt.toString());
                if (reply != null && !reply.trim().isEmpty()) {
                    report.aiReviewed = true;
                    report.aiNote = reply.trim();
                    String upper = reply.toUpperCase(Locale.ROOT);
                    if (upper.contains("VERDICT:SUSPICIOUS") || upper.contains("SUSPICIOUS")) {
                        report.verdict = SUSPICIOUS;
                        report.riskScore = Math.max(report.riskScore, 70);
                    } else if (upper.contains("VERDICT:OK")) {
                        // AI trusts a clean forensic scan.
                        if (report.suspiciousImages == 0) {
                            report.verdict = OK;
                        }
                    }
                }
            } catch (Exception e) {
                report.aiNote = "AI cross-check unavailable: " + e.getMessage();
            }
        }
        return report;
    }

    /* ------------------------------ forensics ------------------------------ */

    private static byte[] decode(String dataUrl) {
        try {
            if (dataUrl == null) {
                return null;
            }
            String b64 = dataUrl.contains(",") ? dataUrl.substring(dataUrl.indexOf(',') + 1) : dataUrl;
            return Base64.getDecoder().decode(b64);
        } catch (Exception e) {
            return null;
        }
    }

    private static BufferedImage toImage(byte[] bytes) {
        try {
            return ImageIO.read(new ByteArrayInputStream(bytes));
        } catch (Exception e) {
            return null;
        }
    }

    /** Average grayscale entropy (0..8) - low means flat/little detail. */
    private static double grayscaleEntropy(BufferedImage src) {
        BufferedImage g = toGray(src, 64);
        int[] hist = new int[256];
        int total = 0;
        for (int y = 0; y < g.getHeight(); y++) {
            for (int x = 0; x < g.getWidth(); x++) {
                int gray = g.getRGB(x, y) & 0xFF;
                hist[gray]++;
                total++;
            }
        }
        double entropy = 0;
        for (int count : hist) {
            if (count > 0) {
                double p = (double) count / total;
                entropy -= p * (Math.log(p) / Math.log(2));
            }
        }
        return entropy;
    }

    /** Fraction of pixels that are nearly the same as the dominant (background) color. */
    private static double blankRatio(BufferedImage src) {
        BufferedImage g = toGray(src, 48);
        int[] hist = new int[256];
        int total = 0, maxBin = 0, maxCount = 0;
        for (int y = 0; y < g.getHeight(); y++) {
            for (int x = 0; x < g.getWidth(); x++) {
                int gray = g.getRGB(x, y) & 0xFF;
                hist[gray]++;
                total++;
                if (hist[gray] > maxCount) {
                    maxCount = hist[gray];
                    maxBin = gray;
                }
            }
        }
        int near = 0;
        for (int y = 0; y < g.getHeight(); y++) {
            for (int x = 0; x < g.getWidth(); x++) {
                int gray = g.getRGB(x, y) & 0xFF;
                if (Math.abs(gray - maxBin) <= 6) {
                    near++;
                }
            }
        }
        return total == 0 ? 1.0 : (double) near / total;
    }

    /** 64-bit average-hash perceptual fingerprint (8x8 grayscale). */
    private static String perceptualHash(BufferedImage src) {
        try {
            BufferedImage g = toGray(src, 8);
            int[] vals = new int[64];
            long sum = 0;
            int i = 0;
            for (int y = 0; y < 8; y++) {
                for (int x = 0; x < 8; x++) {
                    int v = g.getRGB(x, y) & 0xFF;
                    vals[i++] = v;
                    sum += v;
                }
            }
            int avg = (int) (sum / 64);
            StringBuilder sb = new StringBuilder(64);
            for (int v : vals) {
                sb.append(v >= avg ? '1' : '0');
            }
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }

    private static int hamming(String a, String b) {
        if (a == null || b == null || a.length() != b.length()) {
            return 999;
        }
        int d = 0;
        for (int i = 0; i < a.length(); i++) {
            if (a.charAt(i) != b.charAt(i)) {
                d++;
            }
        }
        return d;
    }

    private static BufferedImage toGray(BufferedImage src, int size) {
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, size, size, null);
        g.dispose();
        return out;
    }

    private static String safe(String s) {
        return s == null || s.trim().isEmpty() ? "-" : s.trim();
    }
}
