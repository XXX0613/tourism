package com.tourism.service;

import java.util.List;

public interface BingImageService {
    List<String> getImageUrls();
    String getImageUrl(int index);
}
