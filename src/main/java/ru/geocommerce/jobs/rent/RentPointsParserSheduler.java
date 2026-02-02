package ru.geocommerce.jobs.rent;

import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import ru.geocommerce.jobs.rent.RentPointsParser;

@Component
@RequiredArgsConstructor
public class RentPointsParserSheduler {
    private static final Logger logger = LoggerFactory.getLogger(RentPointsParserSheduler.class);
    private final RentPointsParser parser;

    @Scheduled(fixedDelay = 5, timeUnit = TimeUnit.MINUTES)
    @Async
    public void shedule() {
        try {
            this.parser.parse();
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
    }
}
