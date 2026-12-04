package com.treino.spring_batch.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Slf4j
@Component
public class RelatorioJobListener implements JobExecutionListener {

    @Override
    public void afterJob(JobExecution jobExecution) {
        log.info("=============== RELATORIO FINAL DO JOB ===============");
        log.info("Job: {}", jobExecution.getJobInstance().getJobName());
        log.info("Status: {}", jobExecution.getStatus());
        log.info("Parametros: {}", jobExecution.getJobParameters());

        if (jobExecution.getStartTime() != null && jobExecution.getEndTime() != null) {
            long milisegs = Duration.between(jobExecution.getStartTime(), jobExecution.getEndTime()).toMillis();
            log.info("Duração: {}", milisegs);
        }

        for (StepExecution step : jobExecution.getStepExecutions()) {
            log.info("Step: [{}] status: {} | lidas: {} | filtradas: {} | puladas: {} | gravadas: {} | commits: {} | rollbacks: {}",
                    step.getStepName(),
                    step.getStatus(),
                    step.getReadCount(),
                    step.getFilterCount(),
                    step.getSkipCount(),
                    step.getWriteCount(),
                    step.getCommitCount(),
                    step.getRollbackCount()
            );
        }

        for (Throwable erro : jobExecution.getAllFailureExceptions()) {
            log.error("Falha registrada: {}", erro.getMessage());
        }

        log.info("======================================================");
    }
}
