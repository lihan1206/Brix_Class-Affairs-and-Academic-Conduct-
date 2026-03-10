package com.example.schoolsystem.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class ClassInfoExcelDTO {
    @ExcelProperty("班级名称")
    private String className;

    @ExcelProperty("专业")
    private String major;

    @ExcelProperty("年级")
    private String gradeLevel;

    @ExcelProperty("入学年份")
    private Integer enrollmentYear;
}
