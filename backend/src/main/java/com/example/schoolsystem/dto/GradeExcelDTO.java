package com.example.schoolsystem.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class GradeExcelDTO {
    @ExcelProperty("学生姓名")
    private String fullName;

    @ExcelProperty("学号")
    private String studentId;

    @ExcelProperty("课程")
    private String subject;

    @ExcelProperty("学期")
    private String semester;

    @ExcelProperty("平时成绩")
    private Double regularScore;

    @ExcelProperty("期中成绩")
    private Double midtermScore;

    @ExcelProperty("期末成绩")
    private Double finalScore;
}
