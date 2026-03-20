package com.daka.rocher.utils;

public class ZipAnalysisResult {
    public int imageCount;
    public int txtLineCount;

    @Override
    public String toString() {
        return "Images: " + imageCount + ", Text File Lines: " + txtLineCount;
    }
}