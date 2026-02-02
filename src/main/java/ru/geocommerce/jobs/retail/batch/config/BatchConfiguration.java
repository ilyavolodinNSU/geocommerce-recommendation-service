package ru.geocommerce.jobs.retail.batch.config;

import java.sql.Connection;
import java.util.Map;
import java.util.Set;

import javax.sql.DataSource;

import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.database.JpaItemWriter;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.transaction.PlatformTransactionManager;


import ru.geocommerce.jobs.retail.batch.entity.Building;
import ru.geocommerce.jobs.retail.batch.entity.Node;
import ru.geocommerce.jobs.retail.batch.entity.RetailPointTmp;
import ru.geocommerce.jobs.retail.batch.isochrone.IsochroneService;
import ru.geocommerce.jobs.retail.batch.processor.OsmBuildingProcessor;
import ru.geocommerce.jobs.retail.batch.processor.OsmNodeProcessor;
import ru.geocommerce.jobs.retail.batch.processor.OsmRetailPointProcessor;
import ru.geocommerce.jobs.retail.batch.reader.OsmEntityReader;
import ru.geocommerce.jobs.retail.batch.repository.BuildingsRepository;
import ru.geocommerce.jobs.retail.batch.repository.NodesRepository;
import ru.geocommerce.jobs.retail.batch.repository.RetailPointsTmpRepository;
import ru.geocommerce.jobs.retail.batch.tasklet.AddRetailPointBuildingTasklet;
import de.topobyte.osm4j.core.model.iface.EntityContainer;
import jakarta.persistence.EntityManagerFactory;

@Configuration
@EnableBatchProcessing
public class BatchConfiguration {
    @Bean
    public Job loadRetailPoints(JobRepository jobRepository,
        @Qualifier("importNodes") Step importNodes,
        @Qualifier("importBuildings") Step importBuildings,
        @Qualifier("importRetailPoints") Step importRetailPoints,
        @Qualifier("updateBuildings") Step updateBuildings,
        @Qualifier("resetInterimTables") Step resetInterimTables,
        @Qualifier("swapRetailPointsTables") Step swapRetailPointsTables
    ) {
        return new JobBuilder("loadRetailPoints", jobRepository)
            .start(resetInterimTables)
            .next(importNodes)
            .next(importBuildings)
            .next(importRetailPoints)
            .next(updateBuildings)
            .next(swapRetailPointsTables)
            .next(resetInterimTables)
            .build();
    }

    // nodes
    @Bean
    public Step importNodes(JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            OsmEntityReader reader,
            OsmNodeProcessor processor,
            JpaItemWriter<Node> writer) {
        return new StepBuilder(jobRepository)
            .<EntityContainer, Node>chunk(1000).transactionManager(transactionManager)
            .reader(reader)
            .processor(processor)
            .writer(writer)
            .build();
    }

    @Bean
    @StepScope
    public OsmEntityReader osmEntityReader() {
        OsmEntityReader reader = null;

        try {
            reader = new OsmEntityReader("novosibirsk_oblast-latest.osm.pbf");
        } catch (Exception e) {
            e.printStackTrace();
        }

        return reader;
    }

    @Bean
    public JpaItemWriter<Node> osmNodeWriter(EntityManagerFactory entityManagerFactory) {
        return new JpaItemWriter<Node>(entityManagerFactory);
    }

    // buildings
    @Bean
    public Step importBuildings(JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            OsmEntityReader reader,
            OsmBuildingProcessor processor,
            JpaItemWriter<Building> writer) {
        return new StepBuilder(jobRepository)
            .<EntityContainer, Building>chunk(100).transactionManager(transactionManager)
            .reader(reader)
            .processor(processor)
            .writer(writer)
            .build();
    }

    @Bean
    public JpaItemWriter<Building> osmBuildingWriter(EntityManagerFactory entityManagerFactory) {
        return new JpaItemWriter<Building>(entityManagerFactory);
    }

    // retail points
    @Bean
    public Step importRetailPoints(JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            OsmEntityReader reader,
            OsmRetailPointProcessor processor,
            JpaItemWriter<RetailPointTmp> writer) {
        return new StepBuilder(jobRepository)
            .<EntityContainer, RetailPointTmp>chunk(100).transactionManager(transactionManager)
            .reader(reader)
            .processor(processor)
            .writer(writer)
            .build();
    }

    @Bean
    public JpaItemWriter<RetailPointTmp> osmRetailPointWriter(EntityManagerFactory entityManagerFactory) {
        return new JpaItemWriter<RetailPointTmp>(entityManagerFactory);
    }

    // update building in retail points
    @Bean
    public Step updateBuildings(JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            RetailPointsTmpRepository retailPointsRepository
        ) {
        return new StepBuilder(jobRepository)
            .tasklet(addRetailPointBuildingTasklet(retailPointsRepository), transactionManager)
            .build();
    }
    
    @Bean
    public AddRetailPointBuildingTasklet addRetailPointBuildingTasklet(RetailPointsTmpRepository retailPointsRepository) {
        return new AddRetailPointBuildingTasklet(retailPointsRepository);
    }

    // reset interim
    @Bean
    public Step resetInterimTables(
        JobRepository jobRepository,
        PlatformTransactionManager transactionManager,
        DataSource dataSource
    ) {
        return new StepBuilder(jobRepository)
            .tasklet((contribution, chunkContext) -> {
                try (Connection conn = dataSource.getConnection()) {
                    ScriptUtils.executeSqlScript(conn, new ClassPathResource("/sql/reset_interim_tables.sql"));
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                    throw e;
                }
                return RepeatStatus.FINISHED;
            }, transactionManager)
            .build();
    } 

    // swap retail points tables
    @Bean
    public Step swapRetailPointsTables(
        JobRepository jobRepository,
        PlatformTransactionManager transactionManager,
        DataSource dataSource
    ) {
        return new StepBuilder(jobRepository)
            .tasklet((contribution, chunkContext) -> {
                try (Connection conn = dataSource.getConnection()) {
                    ScriptUtils.executeSqlScript(conn, new ClassPathResource("/sql/swap_retail_points_tables.sql"));
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                    throw e;
                }
                return RepeatStatus.FINISHED;
            }, transactionManager)
            .build();
    } 
}
