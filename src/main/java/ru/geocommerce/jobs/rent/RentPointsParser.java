package ru.geocommerce.jobs.rent;

import lombok.RequiredArgsConstructor;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.geocommerce.jobs.rent.entity.RentPointTmp;
import ru.geocommerce.jobs.rent.repository.RentPointsTmpRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class RentPointsParser {
    private static final Logger logger = LoggerFactory.getLogger(RentPointsParser.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RentPointsTmpRepository rentPointsRepo;
    private final DataSource dataSource;
    private final String TILE_FILE = "/home/ilya/nsu/novosibirsk_tiles.json"; // путь к файлу тайлов
    private final String url = "https://pvz-map.ozon.ru/api/pick-point/map-points";

    public void parse() throws IOException {
        logger.info("Parsing...");

        Map<String, String> headers = getHeaders();
        Map<String, String> cookies = getCookies();

        // Загружаем все тайлы заранее
        JsonNode tiles = objectMapper.readTree(new File(TILE_FILE));
        GeometryFactory geometryFactory = new GeometryFactory();

        for (JsonNode tile : tiles) {
            ObjectNode payload = objectMapper.createObjectNode();
            payload.set("viewPort", tile.get("viewPort"));
            payload.putArray("mapPointTypes").add("AvitoCard");

            try {
                Connection.Response response = Jsoup.connect(url)
                        .ignoreContentType(true)
                        .method(Connection.Method.POST)
                        .headers(headers)
                        .cookies(cookies)
                        .requestBody(payload.toString())
                        .timeout(3000)
                        .execute();

                if (response.statusCode() != 200) continue;

                String body = response.body();
                JsonNode root = objectMapper.readTree(body);
                JsonNode pointsNode = root.get("points");

                if (pointsNode != null && pointsNode.isArray() && pointsNode.size() > 0) {
                    List<RentPointTmp> entities = new ArrayList<>();
                    for (JsonNode rp : pointsNode) {
                        JsonNode opts = rp.get("options");
                        RentPointTmp entity = new RentPointTmp();

                        entity.setId(rp.get("id").asLong());
                        entity.setGeom(geometryFactory.createPoint(
                            new Coordinate(rp.get("lon").asDouble(), rp.get("lat").asDouble())
                        ));
                        entity.setUrl(opts.get("cardUrl").asString());
                        entity.setSquare(opts.get("square").asInt());
                        entity.setPrice(opts.get("price").asInt());
                        entity.setRecommend(true);

                        entities.add(entity);
                    }
                    
                    saveTileResult(entities);
                }

            } catch (Exception e) {
                logger.error(e.getMessage());
            }
        }

        try (java.sql.Connection conn = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(conn, new ClassPathResource("/sql/swap_rent_points_tables.sql"));
        } catch (SQLException e) {
            logger.error(e.getMessage());
        }

        logger.info("Parsing complete");
    }

    @Transactional
    public void saveTileResult(List<RentPointTmp> entities) {
        rentPointsRepo.saveAll(entities);
    }

private Map<String, String> getHeaders() {
    Map<String, String> headers = new HashMap<>();

    headers.put("accept", "application/json, text/plain, */*");
    headers.put("accept-language", "ru-RU,ru;q=0.9,en-US;q=0.8,en;q=0.7");
    headers.put("content-type", "application/json");
    headers.put("origin", "https://pvz-map.ozon.ru");
    headers.put("referer", "https://pvz-map.ozon.ru/");

    headers.put("sec-ch-ua", "\"Chromium\";v=\"140\", \"Not=A?Brand\";v=\"24\", \"Google Chrome\";v=\"140\"");
    headers.put("sec-ch-ua-mobile", "?0");
    headers.put("sec-ch-ua-platform", "\"Linux\"");

    headers.put("sec-fetch-dest", "empty");
    headers.put("sec-fetch-mode", "cors");
    headers.put("sec-fetch-site", "same-origin");

    headers.put("user-agent",
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/140.0.0.0 Safari/537.36");

    headers.put("x-o3-app-name", "orp-openmap-fe");
    headers.put("x-o3-app-version", "release/47155690");

    return headers;
}


private Map<String, String> getCookies() {
    Map<String, String> cookies = new HashMap<>();

    cookies.put("__Secure-ab-group", "7");
    cookies.put("__Secure-ext_xcid", "1123a2ddc418a09d32f6927784e9a788");
    cookies.put("__Secure-user-id", "140299058");
    cookies.put("ob_theme", "SYSTEM");
    cookies.put("xcid", "de1f6d3473ba2b4b3a91642ab2a5fe6c");
    cookies.put("is_adult_confirmed", "true");

    cookies.put("abt_data",
            "7.uuPdIWZDDiuGai-kg0MYrfAeGzbje4rVpbB41VMXj8Iwe5fP4SPXvYce33WjI_KoFGAE1p5prkgTQ2IMGQsvEupeOXARqdpLIU6-44qAtL3xwlVuqwDBQM6yM78aH4isKBX4xs8-9_4Of_pWM-erbIJBUjJKdkOCJEKTKojZs0ZLFTB2s5wmQlnkZJEF8CKG0n2NjAbKl-2XQZo3yQdhvX5q-tPMsKDhHXPhHGrk6Ld7tOKjWhmcIltJdy7K77DsAKjS84VX4mk6ER5fPNa1wnubktXhW2EL-6NXz19JcXN1c-hal72vhVW5ZysmebcQIW0WjlV2JvhKQcU-yF5tWpjBY7VBP17nctGycwj_WRjlBAZ1Q52tFmKwsM_S2tsaEjSedu_ANzZzjtXxsFDLTQbc6FrNiA8vP-ZvK-haOPas_keVJPYJiUV5kxUuXrnkHrYW9uIV-MNQrzaon-iQuWROeP1gk0DIwIBvmR1QrYGHGxGsTtGKlruGYjulD3N1lWTwpQDFpcYxlO5-TMRLWDBfb1Rqs3jswbt5uejoEDBnngw2PqStSbSKJD1_B1c6DT5zDNPpgeUeartiZO6ihkDLb6H4xRfE1M41LTgfY2VvFMrsOwpFv8rvQTgahEiYG5kQRtxRA8OzVvvpkG7Q_k9Dla6Iug");

    cookies.put("__Secure-access-token",
            "10.140299058.XbGhwIYbSFOxsfaYwmZopw.7.AWnX8l_ibgzOSCZW3vy-OYikx0GWW2PdsS2sJudcnr4FcB4J7hdMewm4z0PKo9j-V532LkzmQjkSy3HFjVk77tVHpoYTOVEopP16k9R85M_PuqO7B_s8Mc7c3drzAao__A.20230821195630.20260111103354.ri_8uw_a9SH56GR3Z39qprMc7i2r8OhtFDVKpZ7jdv4.198d0b67dd19135bf");

    cookies.put("__Secure-refresh-token",
            "10.140299058.XbGhwIYbSFOxsfaYwmZopw.7.AWnX8l_ibgzOSCZW3vy-OYikx0GWW2PdsS2sJudcnr4FcB4J7hdMewm4z0PKo9j-V532LkzmQjkSy3HFjVk77tVHpoYTOVEopP16k9R85M_PuqO7B_s8Mc7c3drzAao__A.20230821195630.20260111103354.nOA-wJzXdn5L0MH_jkBIwnM4DyS7LjW2KCHbpamlYRs.14b19feaaf5233086");

    cookies.put("TSDK_trackerSessionId", "1ca0cab4-81ae-1265-cd63");
    cookies.put("__Secure-ETC", "60665f7b3c1cf17d1a2185ca627b1dd0");
    cookies.put("X-O3-INGRESSCOOKIE", "5b7b8a3d1fbdce71e1c785c906308968|8766a9f7d50ef5874ad1fb93ee1ae00c");

    return cookies;
}

}
