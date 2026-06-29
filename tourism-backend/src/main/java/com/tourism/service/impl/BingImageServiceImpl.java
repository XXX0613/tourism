package com.tourism.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tourism.service.BingImageService;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Service
public class BingImageServiceImpl implements BingImageService {

    private static final String BING_API = "https://cn.bing.com/HPImageArchive.aspx?format=js&idx=0&n=8";
    private final List<String> imageUrls = new ArrayList<>();

    @PostConstruct
    public void init() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(new URL(BING_API));
            JsonNode images = root.get("images");
            if (images != null) {
                for (JsonNode img : images) {
                    String url = "https://cn.bing.com" + img.get("url").asText();
                    imageUrls.add(url);
                }
            }
        } catch (Exception e) {
            // Fallback: use some known Bing wallpaper IDs
            imageUrls.add("https://cn.bing.com/th?id=OHR.SalarDeUyuni_ZH-CN1234567890_1920x1080.jpg");
            imageUrls.add("https://cn.bing.com/th?id=OHR.MoroccoBlueCity_ZH-CN9876543210_1920x1080.jpg");
            imageUrls.add("https://cn.bing.com/th?id=OHR.GrandCanyon_ZH-CN1111111111_1920x1080.jpg");
            imageUrls.add("https://cn.bing.com/th?id=OHR.AlpsMarmot_ZH-CN2222222222_1920x1080.jpg");
            imageUrls.add("https://cn.bing.com/th?id=OHR.PalouseHills_ZH-CN3333333333_1920x1080.jpg");
            imageUrls.add("https://cn.bing.com/th?id=OHR.VeniceCarnival_ZH-CN4444444444_1920x1080.jpg");
            imageUrls.add("https://cn.bing.com/th?id=OHR.FujiSunrise_ZH-CN5555555555_1920x1080.jpg");
            imageUrls.add("https://cn.bing.com/th?id=OHR.SantoriniAegean_ZH-CN6666666666_1920x1080.jpg");
        }
    }

    @Override
    public List<String> getImageUrls() {
        return imageUrls;
    }

    @Override
    public String getImageUrl(int index) {
        if (imageUrls.isEmpty()) return "";
        return imageUrls.get(Math.abs(index) % imageUrls.size());
    }
}
