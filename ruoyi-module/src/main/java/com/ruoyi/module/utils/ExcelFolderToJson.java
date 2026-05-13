package com.ruoyi.module.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.util.*;

public class ExcelFolderToJson {


    public static void main(String[] args) {
        // 使用 Scanner 获取用户输入的文件夹路径
        Scanner scanner = new Scanner(System.in);
        System.out.print("请输入文件夹路径: ");
        String folderPath = scanner.nextLine();

        // 获取文件夹中的所有文件
        File folder = new File(folderPath);
        if (!folder.exists() || !folder.isDirectory()) {
            System.out.println("指定的路径不是一个有效的文件夹");
            return;
        }

        // 获取所有的 .xlsx 文件
        File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".xlsx"));
        if (files == null || files.length == 0) {
            System.out.println("文件夹中没有 .xlsx 文件");
            return;
        }

        // 遍历所有 .xlsx 文件并转换为 JSON
        for (File file : files) {
            try {
                // 读取 Excel 文件并将其转换为 List<Map<String, String>>
                List<Map<String, String>> data = readExcelFile(file);

                // 将 List 转换为 JSON 字符串
                String json = convertToJson(data);

                // 获取文件名的前缀部分 (即去掉日期部分)
                String jsonFileName = getJsonFileName(file.getName());

                // 构建输出 JSON 文件路径
                String jsonFilePath = file.getParent() + File.separator + jsonFileName;

                // 将 JSON 写入文件
                writeJsonToFile(json, jsonFilePath);

                System.out.println("成功将 " + file.getName() + " 转换为 " + jsonFilePath);

            } catch (Exception e) {
                System.err.println("处理文件 " + file.getName() + " 时出错: " + e.getMessage());
            }
        }

        // 关闭 scanner
        scanner.close();
    }



    private static List<Map<String, String>> readExcelFile(File file) throws IOException, InvalidFormatException {
        List<Map<String, String>> dataList = new ArrayList<>();

        // 打开文件
        FileInputStream fis = new FileInputStream(file);
        Workbook workbook = WorkbookFactory.create(fis);
//        Sheet sheet = workbook.getSheetAt(0);  // 获取第一个表单  Mtags
        Sheet sheet = workbook.getSheetAt(1);  // 获取第二个表单

        if (sheet == null) {
            System.out.println("表格不存在或为空");
            return dataList; // 直接返回空列表
        }

        // 获取表头（假设第一行是表头）
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) {
            System.out.println("表头为空");
            return dataList; // 直接返回空列表
        }

        int columnCount = headerRow.getPhysicalNumberOfCells();

        // 遍历每一行（从第二行开始）
        for (int i = 1; i <= sheet.getPhysicalNumberOfRows(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) {
                continue; // 如果行为空，则跳过
            }

            Map<String, String> rowData = new HashMap<>();

            for (int j = 0; j < columnCount; j++) {
                String columnName = headerRow.getCell(j) != null ? headerRow.getCell(j).toString() : "无表头";
                String cellValue = "";

                if (row.getCell(j) != null) {
                    cellValue = row.getCell(j).toString();
                }

                rowData.put(columnName, cellValue);
            }

            dataList.add(rowData);
        }

        workbook.close();
        fis.close();

        return dataList;
    }

    // 将 List 转换为 JSON 字符串
    private static String convertToJson(Object data) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.writeValueAsString(data);
    }

    // 将 JSON 写入文件
    private static void writeJsonToFile(String json, String filePath) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("var data ="+json);
        }
    }

    // 从原始文件名中提取文件名的前缀（去掉日期部分）
    private static String getJsonFileName(String fileName) {
        // 找到日期部分的起始位置
        int dashIndex = fileName.lastIndexOf("-");
        if (dashIndex != -1) {
            // 获取去掉日期的前缀部分
            return fileName.substring(0, dashIndex) + ".json";
        }
        // 如果没有日期部分，直接返回文件名 + .json
        return fileName + ".json";
    }
}
