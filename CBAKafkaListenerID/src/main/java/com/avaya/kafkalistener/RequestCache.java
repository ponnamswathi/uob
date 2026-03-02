package com.avaya.kafkalistener;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class RequestCache {
    private static final Map<String, String> cache = new ConcurrentHashMap<>();

    static {
        reloadCache();
        Executors.newSingleThreadScheduledExecutor()
                 .scheduleAtFixedRate(RequestCache::reloadCache, 0, 1, TimeUnit.MINUTES);
    }

    public static void reloadCache() {
        try (BufferedReader br = Files.newBufferedReader(Paths.get(KafkaListenerConstants.WRITE_UUID))) {
            Map<String,String> tmp = new ConcurrentHashMap<>();
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", 4);
                if (parts.length >= 4) {
                    tmp.put(parts[0], line);
                }
            }
            cache.clear();
            cache.putAll(tmp);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String find(String reqId) {
        return cache.get(reqId);
    }
}
