package com.example.schoolsystem.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class ReportExportDTO {
    @ExcelProperty("项目")
    private String item;
    
    @ExcelProperty("数值/状态")
    private String value;
    
    @ExcelProperty("趋势/备注")
    private String trend;
}
