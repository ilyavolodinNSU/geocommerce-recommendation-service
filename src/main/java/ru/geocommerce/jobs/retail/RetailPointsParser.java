package ru.geocommerce.jobs.retail;

import java.util.concurrent.TimeUnit;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RetailPointsParser {
    private final JobOperator jobOperator;
    private final Job loadRetailPoints;

    public void run() {
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                .addLong("run.id", System.currentTimeMillis())
                .toJobParameters();

            this.jobOperator.start(loadRetailPoints, jobParameters);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
