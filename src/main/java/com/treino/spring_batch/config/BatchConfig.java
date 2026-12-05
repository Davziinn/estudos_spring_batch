package com.treino.spring_batch.config;

import com.treino.spring_batch.dto.ProdutoCsvDTO;
import com.treino.spring_batch.entity.ProdutoEntity;
import com.treino.spring_batch.exception.ErroTemporarioException;
import com.treino.spring_batch.exception.ProdutoInvalidoException;
import com.treino.spring_batch.listener.ProdutoSkipListener;
import com.treino.spring_batch.listener.RelatorioJobListener;
import com.treino.spring_batch.processor.ProdutoProcessor;
import com.treino.spring_batch.repository.ProdutoRepository;
import com.treino.spring_batch.tasklet.DownloadArquivoTasklet;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.data.RepositoryItemWriter;
import org.springframework.batch.infrastructure.item.data.builder.RepositoryItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.transaction.PlatformTransactionManager;

import java.nio.file.Path;
import java.time.Duration;

@Configuration
public class BatchConfig {

    // READER: lê o CSV linha por linha e cria um ProdutoCsvDTO para cada uma
    @Bean
    @StepScope
    public FlatFileItemReader<ProdutoCsvDTO> reader (@Value("#{jobParameters['arquivo'] ?: 'produtos-baixado.csv'}") String nomeArquivo) {
        return new FlatFileItemReaderBuilder<ProdutoCsvDTO>()
                .name("produtoCsvReader")
                .resource(new FileSystemResource(Path.of("dados", nomeArquivo)))
                .linesToSkip(1) // pula a linha do cabeçalho
                .delimited() // separador padrâo: vírgula
                .delimiter(",")
                .names("nome", "preco", "estoque") // nomes dos campos no DTO
                .targetType(ProdutoCsvDTO.class) // classe destino
                .build();
    }

    // WRITER: grava cada item válido no banco usando o repository
    @Bean
    public RepositoryItemWriter<ProdutoEntity> writer (ProdutoRepository repository) {
        return new RepositoryItemWriterBuilder<ProdutoEntity>()
                .repository(repository)
                .methodName("save")
                .build();
    }

    @Bean
    public Step baixarArquivoStep (JobRepository jobRepository, PlatformTransactionManager transactionManager, DownloadArquivoTasklet downloadArquivoTasklet) {
        return new StepBuilder("baixarArquivoStep", jobRepository)
                .tasklet(downloadArquivoTasklet, transactionManager)
                .build();
    }

    // STEP: orientação a chunk, bloco de 20 itens
    @Bean
    public Step importarProdutosStep (
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            FlatFileItemReader<ProdutoCsvDTO> reader,
            ProdutoProcessor processor,
            RepositoryItemWriter<ProdutoEntity> writer,
            ProdutoSkipListener skipListener
    ) {

        RetryPolicy retryPolicy = RetryPolicy.builder()
                .maxRetries(3)
                .delay(Duration.ofMillis(100))
                .includes(ErroTemporarioException.class)
                .build();

        return new StepBuilder("importarProdutosStep", jobRepository)
                .<ProdutoCsvDTO, ProdutoEntity>chunk(20)
                .transactionManager(transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .skip(ProdutoInvalidoException.class)
                .skipLimit(30)
                .retryPolicy(retryPolicy)
                .listener(skipListener)
                .build();
    }

    // JOB: o processo completo, com um único step por enquanto
    @Bean
    public Job importarProdutosJob (JobRepository jobRepository, Step baixarArquivoStep, Step importarProdutosStep, RelatorioJobListener relatorio) {
        return new JobBuilder("importarProdutosJob", jobRepository)
                .listener(relatorio)
                .start(baixarArquivoStep)
                .next(importarProdutosStep)
                .build();
    }
}
