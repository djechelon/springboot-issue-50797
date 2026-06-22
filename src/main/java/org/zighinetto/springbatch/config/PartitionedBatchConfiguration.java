package org.zighinetto.springbatch.config;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.partition.Partitioner;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.boot.task.SimpleAsyncTaskExecutorBuilder;
import org.springframework.boot.task.ThreadPoolTaskExecutorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class PartitionedBatchConfiguration {


    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;

    @Bean
    public Job partitionedJob(Step partitionedMasterStep) {
        return new JobBuilder("partitionedJob", jobRepository)
                .start(partitionedMasterStep)
                .build();
    }

    @Bean
    public Step partitionedMasterStep(Step workerStep, Partitioner singlePartitioner, AsyncTaskExecutor partitionTaskExecutor) {
        return new StepBuilder("partitionedMasterStep", jobRepository)
                .partitioner("workerStep", singlePartitioner)
                .step(workerStep)
                .gridSize(1)
                .taskExecutor(partitionTaskExecutor)
                .build();
    }

    @Bean
    public Partitioner singlePartitioner() {
        return gridSize -> {
            Map<String, ExecutionContext> partitions = new HashMap<>();
            partitions.put("partition-0", new ExecutionContext());
            return partitions;
        };
    }

    @Bean
    public Step workerStep(ItemReader<Integer> numberReader, ItemProcessor<Integer, Integer> numberProcessor,
                           ItemWriter<Integer> numberWriter, AsyncTaskExecutor subPartitionTaskExecutor) {
        return new StepBuilder("workerStep", jobRepository)
                .<Integer, Integer>chunk(3)
                .transactionManager(transactionManager)
                .reader(numberReader)
                .processor(numberProcessor)
                .writer(numberWriter)
                .taskExecutor(subPartitionTaskExecutor)
                .build();
    }

    @Bean
    @StepScope
    public ItemReader<Integer> numberReader() {
        return new ListItemReader<>(List.of(1, 2, 3));
    }

    @Bean
    public ItemProcessor<Integer, Integer> numberProcessor() {
        return item -> item * 10;
    }

    @Bean
    public ItemWriter<Integer> numberWriter() {
        return items -> log.info("Writing chunk: {}", items);
    }

    @Bean
    public AsyncTaskExecutor partitionTaskExecutor(ThreadPoolTaskExecutorBuilder builder) {
        return builder.threadNamePrefix("partition-exec-")
                .build();
    }

    @Bean
    public AsyncTaskExecutor subPartitionTaskExecutor(ThreadPoolTaskExecutorBuilder builder) {
        return builder.threadNamePrefix("sub-exec-")
                .build();
    }
}

