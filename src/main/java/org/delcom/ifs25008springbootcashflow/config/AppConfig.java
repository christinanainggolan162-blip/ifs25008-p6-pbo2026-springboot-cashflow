package org.delcom.ifs25008springbootcashflow.config;

import org.delcom.ifs25008springbootcashflow.adapter.ai.OpenAiFinanceService;
import org.delcom.ifs25008springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25008springbootcashflow.adapter.repository.JdbcTransactionRepository;
import org.delcom.ifs25008springbootcashflow.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25008springbootcashflow.adapter.repository.SchemaInitializer;
import org.delcom.ifs25008springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25008springbootcashflow.domain.repository.IFinanceAiService;
import org.delcom.ifs25008springbootcashflow.domain.repository.ITransactionRepository;
import org.delcom.ifs25008springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25008springbootcashflow.usecase.AuthUseCase;
import org.delcom.ifs25008springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.ifs25008springbootcashflow.usecase.FinanceUseCase;
import org.delcom.ifs25008springbootcashflow.usecase.UserUseCase;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Composition root: seluruh wiring bean ada di sini. */
@Configuration
public class AppConfig {

    @Bean
    public IUserRepository userRepository(DataSource dataSource) {
        SchemaInitializer.initialize(dataSource);
        return new JdbcUserRepository(dataSource);
    }

    @Bean
    public ITransactionRepository transactionRepository(DataSource dataSource, IUserRepository users) {
        // parameter users memastikan tabel users (FK) dibuat lebih dulu
        return new JdbcTransactionRepository(dataSource);
    }

    @Bean
    public IFinanceAiService financeAiService(
            @Value("${app.openai.endpoint:}") String endpoint,
            @Value("${app.openai.key:}") String key,
            @Value("${app.openai.model:}") String model) {
        return new OpenAiFinanceService(endpoint, key, model);
    }

    @Bean
    public FileStorage fileStorage(@Value("${app.upload-dir}") String uploadDir) {
        return new FileStorage(uploadDir);
    }

    @Bean
    public FinancePresenter financePresenter() {
        return new FinancePresenter();
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository users) {
        return new AuthUseCase(users);
    }

    @Bean
    public UserUseCase userUseCase(IUserRepository users) {
        return new UserUseCase(users);
    }

    @Bean
    public FinanceUseCase financeUseCase(ITransactionRepository transactions) {
        return new FinanceUseCase(transactions);
    }

    @Bean
    public FinanceAiUseCase financeAiUseCase(IFinanceAiService ai, ITransactionRepository transactions) {
        return new FinanceAiUseCase(ai, transactions);
    }

    @Bean
    public ApplicationRunner seedRootAdmin(
            AuthUseCase authUseCase,
            @Value("${app.root-username}") String rootUsername,
            @Value("${app.root-password}") String rootPassword) {
        return args -> authUseCase.ensureRootAdmin(rootUsername, rootPassword);
    }

    @Bean
    public WebMvcConfigurer uploadsResourceConfigurer(FileStorage fileStorage) {
        return new WebMvcConfigurer() {
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                String location = fileStorage.root().toUri().toString();
                if (!location.endsWith("/")) {
                    location += "/";
                }
                registry.addResourceHandler("/uploads/**").addResourceLocations(location);
            }
        };
    }
}
