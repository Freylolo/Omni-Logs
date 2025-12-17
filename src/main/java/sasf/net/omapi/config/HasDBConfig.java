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
@EnableJpaRepositories(entityManagerFactoryRef = "hasEntityManagerFactory", 
    transactionManagerRef = "hasTransactionManager", 
    basePackages = {"sasf.net.omapi.repository.has" })
public class HasDBConfig {

	
    @Bean
	@Primary
    @ConfigurationProperties("spring.datasource.has")
    public DataSourceProperties hasDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
	@Primary
    @ConfigurationProperties("spring.datasource.has.configuration")
    public DataSource hasDataSource() {
        return hasDataSourceProperties().initializeDataSourceBuilder()
                .type(HikariDataSource.class).build();
    }

    @Bean(name = "hasEntityManagerFactory")
	@Primary
    public LocalContainerEntityManagerFactoryBean hasEntityManagerFactory(
            EntityManagerFactoryBuilder builder) {
    	Map<String, Object> properties = new HashMap<>();
    	properties.put("hibernate.default_schema", "public");
        return builder
                .dataSource(hasDataSource())
                .properties(properties)
                .packages("sasf.net.omapi.model.has")
                .build();
    }

    @Bean
	@Primary
    public PlatformTransactionManager hasTransactionManager(
            final @Qualifier("hasEntityManagerFactory") LocalContainerEntityManagerFactoryBean hasEntityManagerFactory) {
        return new JpaTransactionManager(hasEntityManagerFactory.getObject());
    }
}
