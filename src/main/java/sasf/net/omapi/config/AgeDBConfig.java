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
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import com.zaxxer.hikari.HikariDataSource;

@Configuration
@EnableJpaRepositories(
	basePackages = "sasf.net.omapi.repository.age",
	entityManagerFactoryRef = "ageEntityManagerFactory", 
	transactionManagerRef = "ageTransactionManager")
public class AgeDBConfig {

	
    @Bean
    @ConfigurationProperties("spring.datasource.age")
    public DataSourceProperties ageDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties("spring.datasource.age.configuration")
    public DataSource ageDataSource() {
        return ageDataSourceProperties().initializeDataSourceBuilder()
                .type(HikariDataSource.class).build();
    }

    @Bean(name = "ageEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean ageEntityManagerFactory(
            EntityManagerFactoryBuilder builder) {
    	Map<String, Object> properties = new HashMap<>();
    	properties.put("hibernate.default_schema", "public");
        return builder
                .dataSource(ageDataSource())
                .properties(properties)
                .packages("sasf.net.omapi.model.age")
                .build();
    }

    @Bean
    public PlatformTransactionManager ageTransactionManager(
            final @Qualifier("ageEntityManagerFactory") LocalContainerEntityManagerFactoryBean ageEntityManagerFactory) {
        return new JpaTransactionManager(ageEntityManagerFactory.getObject());
    }

}
