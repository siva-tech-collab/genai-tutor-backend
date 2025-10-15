package com.genai.tutor.config;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

@Configuration
public class DatabaseConfig {

    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource ds = new DriverManagerDataSource();
        // MySQL JDBC driver
        ds.setDriverClassName("com.mysql.cj.jdbc.Driver");
        // URL format: jdbc:mysql://host:port/database_name?useSSL=false&serverTimezone=UTC
        ds.setUrl("jdbc:mysql://localhost:3306/genai_tutor?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true");
        ds.setUsername("tutor_user"); // your MySQL username
        ds.setPassword("password123"); // your MySQL password
        return ds;
    }

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
