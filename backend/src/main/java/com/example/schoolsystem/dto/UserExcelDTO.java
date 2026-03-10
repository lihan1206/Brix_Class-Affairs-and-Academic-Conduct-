package com.example.schoolsystem.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class UserExcelDTO {
    @ExcelProperty("姓名")
    private String fullName;

    @ExcelProperty("学号")
    private String studentId;

    @ExcelProperty("工号")
    private String teacherId;

    @ExcelProperty("联系方式")
    private String phoneNumber;

    @ExcelProperty("邮箱")
    private String email;

    @ExcelProperty("宿舍")
    private String dormitory;
    
    @ExcelProperty("家长联系方式")
    private String parentPhone;
}
