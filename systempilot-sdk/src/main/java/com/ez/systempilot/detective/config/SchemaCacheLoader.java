package com.ez.systempilot.detective.config;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SchemaCacheLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SchemaCacheLoader.class);

    private final DataSource dataSource;
    private volatile String schemaCache = "";

    public SchemaCacheLoader(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public String schemaCache() {
        return schemaCache;
    }

    @Override
    public void run(String... args) {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            ResultSet tables = metaData.getTables(connection.getCatalog(), null, "%", new String[]{"TABLE"});
            List<String> tableDefs = new ArrayList<>();
            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                List<String> columns = new ArrayList<>();
                try (ResultSet cols = metaData.getColumns(connection.getCatalog(), null, tableName, "%")) {
                    while (cols.next()) {
                        String col = cols.getString("COLUMN_NAME");
                        String type = cols.getString("TYPE_NAME");
                        columns.add(col + " " + type);
                    }
                }
                tableDefs.add(tableName + "(" + String.join(", ", columns) + ")");
            }
            this.schemaCache = String.join("; ", tableDefs);
            log.info("Schema缓存生成完成, tables={}, length={}", tableDefs.size(), schemaCache.length());
        } catch (Exception e) {
            this.schemaCache = "Schema unavailable: " + e.getMessage();
            log.warn("生成Schema缓存失败: {}", e.getMessage());
        }
    }
}
