package com.koreait.koreaitparkingsystem.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

@Slf4j
public enum DBConnection {
    INSTANCE;

    private final HikariDataSource dataSource;

    DBConnection() {
        HikariConfig config = new HikariConfig();

        // setting.properties 읽기
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("setting.properties")) {
            if (input == null) {
                throw new RuntimeException("⚠ setting.properties 파일을 classpath에서 찾을 수 없습니다.");
            }
            props.load(input);
        } catch (IOException e) {
            throw new RuntimeException("setting.properties 로드 실패", e);
        }

        // DB 연결 정보 세팅
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        config.setJdbcUrl(props.getProperty("db.url"));
        config.setUsername(props.getProperty("db.username"));
        config.setPassword(props.getProperty("REMOVED_CREDENTIAL"));

        // HikariCP 옵션
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        dataSource = new HikariDataSource(config);
    }

    public Connection getConnection() throws SQLException {
        log.info("DBConnection getConnection() 호출");
        return dataSource.getConnection();
    }
}
