package com.daka.rocher.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.function.Consumer;

public class ProgressTrackingInputStream extends InputStream {
    private final InputStream inputStream;
    private final long totalSize;
    private final Consumer<Long> progressCallback;
    private long bytesRead = 0;
    private long lastReported = 0;

    public ProgressTrackingInputStream(InputStream inputStream, long totalSize, 
                                     Consumer<Long> progressCallback) {
        this.inputStream = inputStream;
        this.totalSize = totalSize;
        this.progressCallback = progressCallback;
    }
    
    @Override
    public int read() throws IOException {
        int data = inputStream.read();
        if (data != -1) {
            bytesRead++;
            updateProgress();
        }
        return data;
    }
    
    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        int count = inputStream.read(b, off, len);
        if (count > 0) {
            bytesRead += count;
            updateProgress();
        }
        return count;
    }
    
    private void updateProgress() {
        // Report every 64MB
        long reportInterval = 64 * 1024 * 1024;
        if (bytesRead - lastReported >= reportInterval || bytesRead == totalSize) {
            progressCallback.accept(bytesRead);
            lastReported = bytesRead;
        }
    }
    
    @Override
    public void close() throws IOException {
        inputStream.close();
    }
}