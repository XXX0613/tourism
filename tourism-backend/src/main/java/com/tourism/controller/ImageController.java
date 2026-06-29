package com.tourism.controller;

import com.tourism.service.BingImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.List;

@RestController
@RequestMapping("/api/images")
public class ImageController {

    @Autowired
    private BingImageService bingImageService;

    @GetMapping("/bing/list")
    public List<String> list() {
        return bingImageService.getImageUrls();
    }

    @GetMapping("/bing/{index}")
    public void bing(@PathVariable int index, HttpServletResponse response) throws IOException {
        String targetUrl = bingImageService.getImageUrl(index);
        if (targetUrl.isEmpty()) {
            response.setStatus(404);
            return;
        }

        URL url = new URL(targetUrl);
        URLConnection conn = url.openConnection();
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        String contentType = conn.getContentType();
        if (contentType != null) {
            response.setContentType(contentType);
        }
        response.setHeader("Cache-Control", "public, max-age=86400");

        try (InputStream in = conn.getInputStream()) {
            byte[] buffer = new byte[4096];
            int len;
            while ((len = in.read(buffer)) != -1) {
                response.getOutputStream().write(buffer, 0, len);
            }
        }
    }
}
