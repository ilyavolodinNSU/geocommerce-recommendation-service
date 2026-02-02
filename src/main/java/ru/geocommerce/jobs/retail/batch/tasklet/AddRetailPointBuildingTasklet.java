package ru.geocommerce.jobs.retail.batch.tasklet;

import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ru.geocommerce.jobs.retail.batch.repository.RetailPointsTmpRepository;

@RequiredArgsConstructor
public class AddRetailPointBuildingTasklet implements Tasklet {
    private final RetailPointsTmpRepository retailPointsRepository;

    @Override
    @Transactional
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        this.retailPointsRepository.updateBuildings();

        return RepeatStatus.FINISHED;
    }
}
