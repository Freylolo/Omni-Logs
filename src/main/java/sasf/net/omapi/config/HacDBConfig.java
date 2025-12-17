package sasf.net.omapi.config;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import com.zaxxer.hikari.HikariDataSource;

@Configuration
@EnableJpaRepositories(entityManagerFactoryRef = "hacEntityManagerFactory", 
    transactionManagerRef = "hacTransactionManager", 
    basePackages = {"sasf.net.omapi.repository.hac" })
public class HacDBConfig {

    @Bean
    @ConfigurationProperties("spring.datasource.hac")
    public DataSourceProperties hacDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties("spring.datasource.hac.configuration")
    public DataSource hacDataSource() {
        return hacDataSourceProperties().initializeDataSourceBuilder()
                .type(HikariDataSource.class).build();
    }

    @Bean(name = "hacEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean hacEntityManagerFactory(
            EntityManagerFactoryBuilder builder) {
    	Map<String, Object> properties = new HashMap<>();
    	properties.put("hibernate.default_schema", "public");
        return builder
                .dataSource(hacDataSource())
                .properties(properties)
                .packages("sasf.net.omapi.model.hac")
                .build();
    }

    @Bean
    public PlatformTransactionManager hacTransactionManager(
            final @Qualifier("hacEntityManagerFactory") LocalContainerEntityManagerFactoryBean hacEntityManagerFactory) {
        return new JpaTransactionManager(hacEntityManagerFactory.getObject());
    }
}
