package org.delcom.demoifs18005springbootcashflow.config;

import org.delcom.demoifs18005springbootcashflow.adapter.ai.OpenAiFinanceService;
import org.delcom.demoifs18005springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.demoifs18005springbootcashflow.adapter.repository.JdbcTransactionRepository;
import org.delcom.demoifs18005springbootcashflow.adapter.repository.JdbcUserRepository;
import org.delcom.demoifs18005springbootcashflow.adapter.repository.SchemaInitializer;
import org.delcom.demoifs18005springbootcashflow.adapter.storage.FileStorage;
import org.delcom.demoifs18005springbootcashflow.domain.repository.IFinanceAiService;
import org.delcom.demoifs18005springbootcashflow.domain.repository.ITransactionRepository;
import org.delcom.demoifs18005springbootcashflow.domain.repository.IUserRepository;
import org.delcom.demoifs18005springbootcashflow.usecase.AuthUseCase;
import org.delcom.demoifs18005springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.demoifs18005springbootcashflow.usecase.FinanceUseCase;
import org.delcom.demoifs18005springbootcashflow.usecase.UserUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.sql.DataSource;

/**
 * Spring Composition Root wiring domain ports, JDBC/AI/storage adapters, and use cases.
 */
@Configuration
public class AppConfig {

    @Bean
    public IUserRepository userRepository(DataSource dataSource) {
        SchemaInitializer.initialize(dataSource);
        return new JdbcUserRepository(dataSource);
    }

    @Bean
    public ITransactionRepository transactionRepository(DataSource dataSource) {
        return new JdbcTransactionRepository(dataSource);
    }

    @Bean
    public IFinanceAiService financeAiService(
            @Value("${app.openai.endpoint:}") String endpoint,
            @Value("${app.openai.key:}") String apiKey,
            @Value("${app.openai.model:}") String model
    ) {
        return new OpenAiFinanceService(endpoint, apiKey, model);
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository userRepository) {
        return new AuthUseCase(userRepository);
    }

    @Bean
    public UserUseCase userUseCase(IUserRepository userRepository) {
        return new UserUseCase(userRepository);
    }

    @Bean
    public FinanceUseCase financeUseCase(ITransactionRepository transactionRepository) {
        return new FinanceUseCase(transactionRepository);
    }

    @Bean
    public FinanceAiUseCase financeAiUseCase(IFinanceAiService financeAiService, FinanceUseCase financeUseCase) {
        return new FinanceAiUseCase(financeAiService, financeUseCase);
    }

    @Bean
    public FinancePresenter financePresenter() {
        return new FinancePresenter();
    }

    @Bean
    public FileStorage fileStorage(@Value("${app.upload-dir:uploads}") String uploadDir) {
        return new FileStorage(uploadDir);
    }

    @Bean
    public ApplicationRunner seedRootAdmin(
            AuthUseCase authUseCase,
            @Value("${app.root-username:admin}") String rootUsername,
            @Value("${app.root-password:admin}") String rootPassword
    ) {
        return args -> authUseCase.ensureRootAdmin(rootUsername, rootPassword);
    }

    @Bean
    public WebMvcConfigurer uploadsResourceConfigurer(FileStorage fileStorage) {
        return new WebMvcConfigurer() {
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                String uri = fileStorage.getRootDir().toUri().toString();
                String location = uri.endsWith("/") ? uri : uri + "/";
                registry.addResourceHandler("/uploads/**")
                        .addResourceLocations(location);
            }
        };
    }
}
