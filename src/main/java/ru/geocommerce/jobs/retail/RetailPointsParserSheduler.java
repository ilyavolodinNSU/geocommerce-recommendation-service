package ru.geocommerce.jobs.retail;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RetailPointsParserSheduler {
    private static final Logger logger = LoggerFactory.getLogger(RetailPointsParserSheduler.class);

    private final String OSM_URI = "https://download.openstreetmap.fr/extracts/russia/siberian_federal_district/novosibirsk_oblast-latest.osm.pbf";
    private final String osmUpdateFile = "latest_osm_update.properties";
    private final String TIME_PROPERTY_KEY = "last.update.time";

    private final RetailPointsParser retailPointsParser;

    @Scheduled(fixedRate = 6, timeUnit = TimeUnit.HOURS)
    @Async
    public void checkUpdate() {
        logger.info("Check update .osm.pbf file");

        try {
            Instant instant = getLastModifiedWithRetry(OSM_URI, 100, 3000);

            if (instant.equals(loadTime())) {
                logger.info("Update not found");
                return;
            }

            logger.info("Update found");

            String osmPath = downloadOsm(new URI(OSM_URI));

            saveTime(instant);

            retailPointsParser.run();

            Files.delete(Path.of(osmPath));

            logger.info("Deleted .osm.pbf");
        } catch (Exception e) {
           logger.error(e.getMessage());
           e.printStackTrace();
        }
    }

    private Instant getLastModifiedWithRetry(String uri, int retries, int delayMs) throws Exception {
        for (int i = 0; i < retries; i++) {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URI(uri).toURL().openConnection();
                conn.setRequestMethod("HEAD");
                conn.connect();

                String lastModified = conn.getHeaderField("Last-Modified");

                ZonedDateTime zdt = ZonedDateTime.parse(lastModified, DateTimeFormatter.RFC_1123_DATE_TIME);
                return zdt.toInstant();
            } catch (Exception e) {
                logger.error(e.getMessage());
                Thread.sleep(delayMs);
            }
        }

        return null;
    }

    private String downloadOsm(URI uri) throws IOException {
        logger.info("Downloading .osm.pbf");

        String path = "novosibirsk_oblast-latest.osm.pbf";

        try (InputStream in = uri.toURL().openStream()) {
            Files.copy(in, Path.of(path), StandardCopyOption.REPLACE_EXISTING);
        }

        logger.info("Download .osm.pbf complete");

        return path;
    }

    public void saveTime(Instant instant) throws IOException {
        Properties props = new Properties();
        Path configPath = Paths.get(this.osmUpdateFile);
        
        if (Files.exists(configPath)) {
            try (InputStream input = Files.newInputStream(configPath)) {
                props.load(input);
            }
        }
        
        props.setProperty(this.TIME_PROPERTY_KEY, instant.toString());
        
        try (OutputStream output = Files.newOutputStream(configPath)) {
            props.store(output, "Last update time stored");
        }
    }

    public Instant loadTime() throws IOException {
        Properties props = new Properties();
        Path configPath = Paths.get(osmUpdateFile);
        
        if (Files.exists(configPath)) {
            try (InputStream input = Files.newInputStream(configPath)) {
                props.load(input);
                String timeStr = props.getProperty(TIME_PROPERTY_KEY);
                return timeStr != null ? Instant.parse(timeStr) : null;
            }
        }
        return null;
    }
}
