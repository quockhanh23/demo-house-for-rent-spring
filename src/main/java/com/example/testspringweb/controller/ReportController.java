package com.example.testspringweb.controller;

import com.example.testspringweb.common.ActionNotification;
import com.example.testspringweb.common.CommonConstant;
import com.example.testspringweb.exption.InvalidException;
import com.example.testspringweb.models.House;
import com.example.testspringweb.models.Report;
import com.example.testspringweb.repository.ReportRepository;
import com.example.testspringweb.services.HouseService;
import com.example.testspringweb.services.NotificationService;
import com.example.testspringweb.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Optional;


@RestController
@CrossOrigin("*")
@RequestMapping("/api/reposts")
@RequiredArgsConstructor
public class ReportController {

    private final ReportRepository reportRepository;

    private final NotificationService notificationService;

    private final UserService userService;

    private final HouseService houseService;

    @GetMapping("/getAllRepostByIdHouse")
    public ResponseEntity<Object> getAllRepostByIdHouse(@RequestParam Long idHouse) {
        // Chỉ đếm báo cáo chưa được admin xử lý
        return new ResponseEntity<>(reportRepository.countAllByIdHouseAndStatus(idHouse, CommonConstant.ACTIVE), HttpStatus.OK);
    }

    @PostMapping("/createReport")
    public ResponseEntity<Object> createReport(@RequestBody Report report) {
        if (report.getIdUserReport() == null) {
            throw new InvalidException("Bạn cần đăng nhập để báo cáo");
        }
        if (report.getIdHouse() == null) {
            throw new InvalidException("Không tìm thấy nhà");
        }
        String content = report.getContent() == null ? "" : report.getContent().trim();
        if (content.isEmpty()) {
            throw new InvalidException("Nội dung báo cáo không được để trống");
        }
        if (content.length() > 500) {
            throw new InvalidException("Nội dung báo cáo tối đa 500 kí tự");
        }
        report.setContent(content);
        House house = houseService.getDetailHouse(report.getIdHouse());
        if (report.getIdUserReport().equals(house.getIdUser())) {
            throw new InvalidException("Bạn không thể báo cáo nhà của chính mình");
        }
        List<Report> reports = reportRepository.getAllByIdHouse(report.getIdHouse());
        if (!CollectionUtils.isEmpty(reports)) {
            for (Report value : reports) {
                // Chỉ chặn khi báo cáo cũ còn chờ xử lý; admin đã xử lý thì được báo cáo lại
                if (value.getIdUserReport().equals(report.getIdUserReport())
                        && CommonConstant.ACTIVE.equals(value.getStatus())) {
                    throw new InvalidException("Bạn đã báo cáo nhà này, báo cáo đang chờ admin xử lý");
                }
            }
        }
        report.setUsername(userService.getUsername(report.getIdUserReport()));
        report.setCreatedAt(new Date());
        report.setStatus(CommonConstant.ACTIVE);
        reportRepository.save(report);
        notificationService.createNotification(report.getIdHouse(), report.getIdUserReport(),
                ActionNotification.REPORT, null);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/updateStatusReport")
    public ResponseEntity<Object> updateStatusReport(@RequestParam Long idReport) {
        boolean result = true;
        Optional<Report> reportOptional = reportRepository.findById(idReport);
        if (reportOptional.isPresent()) {
            reportOptional.get().setStatus(CommonConstant.INACTIVE);
            reportOptional.get().setUpdatedAt(new Date());
            reportRepository.save(reportOptional.get());
        } else {
            result = false;
        }
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
