package com.example.demo.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;

@Component
public class DatabaseConnection implements CommandLineRunner {
    private final DataSource dataSource;

    public DatabaseConnection(DataSource dataSource){
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) {
        try (Connection conn = dataSource.getConnection()){
            System.out.println("Successfully connected to MySQL: " + conn.getMetaData().getURL());
        } catch (Exception e) {
            System.err.println("Database connection failed " + e.getMessage());
        }
    }
}
