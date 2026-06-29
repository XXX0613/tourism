package com.tourism.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tourism.service.BingImageService;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;

@Service
public class BingImageServiceImpl implements BingImageService {

    private static final String BING_API = "https://cn.bing.com/HPImageArchive.aspx?format=js&idx=0&n=8";
    private static final String IMAGE_DIR = "./images/";
    private final List<String> localPaths = new ArrayList<>();

    @PostConstruct
    public void init() {
        File dir = new File(IMAGE_DIR);
        if (!dir.exists()) dir.mkdirs();

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(new URL(BING_API));
            JsonNode images = root.get("images");
            if (images != null) {
                int i = 0;
                for (JsonNode img : images) {
                    String bingUrl = "https://cn.bing.com" + img.get("url").asText();
                    String localFile = IMAGE_DIR + "bing_" + i + ".jpg";
                    downloadFile(bingUrl, localFile);
                    localPaths.add(localFile);
                    i++;
                }
            }
        } catch (Exception e) {
            // Download failed, generate placeholder images
            generatePlaceholders();
        }

        if (localPaths.isEmpty()) {
            generatePlaceholders();
        }
    }

    private void downloadFile(String urlStr, String localFile) {
        try {
            File f = new File(localFile);
            if (f.exists() && f.length() > 0) return; // already downloaded

            URL url = new URL(urlStr);
            URLConnection conn = url.openConnection();
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            try (InputStream in = conn.getInputStream();
                 FileOutputStream out = new FileOutputStream(f)) {
                byte[] buf = new byte[8192];
                int len;
                while ((len = in.read(buf)) != -1) {
                    out.write(buf, 0, len);
                }
            }
        } catch (Exception e) {
            // skip failed download, will use placeholder
        }
    }

    private void generatePlaceholders() {
        // Generate simple colored images as fallback
        String[] colors = {
            "#FF6B6B", "#4ECDC4", "#45B7D1", "#96CEB4",
            "#FFEAA7", "#DDA0DD", "#98D8C8", "#F7DC6F"
        };
        for (int i = 0; i < 8; i++) {
            String path = IMAGE_DIR + "bing_" + i + ".jpg";
            File f = new File(path);
            if (f.exists() && f.length() > 0) continue;
            try {
                generateColoredImage(f, colors[i], 1200, 600);
                localPaths.add(path);
            } catch (Exception ignored) {}
        }
    }

    private void generateColoredImage(File file, String hexColor, int width, int height) throws Exception {
        // Generate a minimal valid JPEG with solid color
        // Using javax.imageio to create a simple colored image
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = img.createGraphics();
        g.setColor(java.awt.Color.decode(hexColor));
        g.fillRect(0, 0, width, height);
        g.dispose();
        javax.imageio.ImageIO.write(img, "jpg", file);
    }

    @Override
    public List<String> getImageUrls() {
        List<String> urls = new ArrayList<>();
        for (String path : localPaths) {
            urls.add(path.replace("./", "/"));
        }
        return urls;
    }

    @Override
    public String getImageUrl(int index) {
        if (localPaths.isEmpty()) return "";
        String path = localPaths.get(Math.abs(index) % localPaths.size());
        return path.replace("./", "/");
    }
}
