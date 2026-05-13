package com.ruoyi.module.utils;
import java.sql.*;
import java.util.*;

public class SQLiteTableCreator {
    public static void main(String[] args) {
        // SQLite 数据库路径
        String dbUrl = "jdbc:sqlite:E:/SQLite/Mtags.db";  // 确保此路径是有效的

        // List 用来存储查询结果
        List<String> urlList = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(dbUrl);  // 获取连接
             Statement stmt = conn.createStatement()) {

            // 查询 mtags 表中所有不同的 url
            String query = "SELECT DISTINCT url FROM mtags";
            ResultSet rs = stmt.executeQuery(query);

            // 将查询结果放入 List
            while (rs.next()) {
                String url = rs.getString("url");
                urlList.add(url);
            }

            rs.close();

            // 打印 List 中的所有 URL
            System.out.println("URLs fetched from database:");
            for (String url : urlList) {
                System.out.println(url);
            }

            // 继续处理 List 中的 URL
            for (String url : urlList) {
                // 清理 URL，去除非法字符（例如 / 和 .）
                String tableName = url.replaceAll("[^a-zA-Z0-9_]", "_");

                // 打印出当前处理的 URL 和对应的表名，帮助调试
                System.out.println("Processing URL: " + url);
                System.out.println("Table name: " + tableName);

                // 创建新表的 SQL 语句，包含 host, subMain, url, ip, tag, version 字段
                String createTableSQL = String.format(
                        "CREATE TABLE IF NOT EXISTS \"%s\" (" +
                                "\"host\" TEXT, " +
                                "\"subMain\" TEXT, " +
                                "\"url\" TEXT, " +
                                "\"ip\" TEXT, " +
                                "\"tag\" TEXT, " +
                                "\"version\" TEXT);", tableName);

                try {
                    // 执行创建表的 SQL
                    stmt.executeUpdate(createTableSQL);
                    System.out.println("Table created for URL: " + url);
                } catch (SQLException e) {
                    System.out.println("Error creating table for URL: " + url);
                    e.printStackTrace();  // 输出详细错误信息
                }
            }

        } catch (SQLException e) {
            System.out.println("Error connecting to database");
            e.printStackTrace();
        }
    }
}

