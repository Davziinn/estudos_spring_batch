package com.treino.spring_batch.tasklet;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Component
@StepScope
public class DownloadArquivoTasklet implements Tasklet {

    private static final Logger log = LoggerFactory.getLogger(DownloadArquivoTasklet.class);

    private final Path destino;

    public DownloadArquivoTasklet(
            @Value("#{jobParameters['arquivo'] ?: 'produtos-baixados.csv'}") String nomeArquivo
    ) {
        this.destino = Path.of("dados", nomeArquivo);
    }


    @Override
    public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        try {
            Files.createDirectories(destino.getParent());

            try (InputStream origem = new ClassPathResource("produtos.csv").getInputStream()) {
                Files.copy(origem, destino, StandardCopyOption.REPLACE_EXISTING);
            }

            log.info("Arquivo baixado para: {}", destino.toAbsolutePath());
            return RepeatStatus.FINISHED;

        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao baixar o arquivo", e);
        }
    }
}
