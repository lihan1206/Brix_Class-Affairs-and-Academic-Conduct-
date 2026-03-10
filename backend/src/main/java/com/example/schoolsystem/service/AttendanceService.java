package com.example.schoolsystem.service;

import com.example.schoolsystem.entity.Attendance;
import com.example.schoolsystem.entity.AttendanceStatus;
import com.example.schoolsystem.repository.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }

    public List<Attendance> getStudentAttendance(Long studentId) {
        return attendanceRepository.findByStudentId(studentId);
    }

    public Attendance createAttendance(Attendance attendance) {
        return attendanceRepository.save(attendance);
    }

    public Map<String, Object> getAttendanceTrend(int days) {
        List<String> dates = new ArrayList<>();
        List<Integer> rates = new ArrayList<>();
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(days - 1);
        for (int i = 0; i < days; i++) {
            LocalDate d = start.plusDays(i);
            List<Attendance> list = attendanceRepository.findByDate(d);
            int total = list.size();
            int present = (int) list.stream().filter(a -> a.getStatus() != AttendanceStatus.ABSENT).count();
            int rate = total == 0 ? 0 : (int) Math.round((present * 100.0) / total);
            dates.add(d.getDayOfWeek().getValue() == 1 ? "周一"
                    : d.getDayOfWeek().getValue() == 2 ? "周二"
                    : d.getDayOfWeek().getValue() == 3 ? "周三"
                    : d.getDayOfWeek().getValue() == 4 ? "周四"
                    : d.getDayOfWeek().getValue() == 5 ? "周五"
                    : d.getDayOfWeek().getValue() == 6 ? "周六" : "周日");
            rates.add(rate);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("rates", rates);
        return result;
    }
}
