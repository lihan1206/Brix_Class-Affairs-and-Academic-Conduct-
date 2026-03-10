package com.example.schoolsystem.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class AcademicWarningExcelDTO {
    @ExcelProperty("学生姓名")
    private String studentName;

    @ExcelProperty("预警类型")
    private String ruleType;

    @ExcelProperty("预警级别")
    private String level;

    @ExcelProperty("触发时间")
    private String warningDate;

    @ExcelProperty("预警原因")
    private String reason;

    @ExcelProperty("状态")
    private String status;
}
