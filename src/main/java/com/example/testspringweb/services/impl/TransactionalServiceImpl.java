package com.example.testspringweb.services.impl;

import com.example.testspringweb.common.CommonConstant;
import com.example.testspringweb.common.HouseConstant;
import com.example.testspringweb.common.TransactionalConstant;
import com.example.testspringweb.dto.TransactionalHistoryUser;
import com.example.testspringweb.dto.UserDTOResponse;
import com.example.testspringweb.exption.InvalidException;
import com.example.testspringweb.models.House;
import com.example.testspringweb.models.Transactional;
import com.example.testspringweb.repository.HouseRepository;
import com.example.testspringweb.repository.TransactionalRepository;
import com.example.testspringweb.services.CommonService;
import com.example.testspringweb.services.HouseService;
import com.example.testspringweb.services.TransactionalService;
import com.example.testspringweb.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionalServiceImpl implements TransactionalService {

    private static final int DAYS_PER_MONTH = 30;

    private final UserService userService;

    private final HouseService houseService;

    private final TransactionalRepository transactionalRepository;

    private final HouseRepository houseRepository;

    private final CommonService commonService = new CommonService();

    @Override
    public Transactional getDetailTransactional(Long transactionalId) {
        Optional<Transactional> transactional = transactionalRepository.findById(transactionalId);
        if (transactional.isEmpty()) {
            throw new InvalidException("Invalid transactional");
        }
        return transactional.get();
    }

    /** Đọc đơn và khóa dòng tới hết transaction: hai thao tác đổi trạng thái cùng lúc không thể cùng qua bước kiểm tra */
    private Transactional getForUpdate(Long transactionalId) {
        return transactionalRepository.findByIdForUpdate(transactionalId)
                .orElseThrow(() -> new InvalidException("Invalid transactional"));
    }

    // Khóa dòng nhà trong transaction: các đơn đặt cùng một nhà phải xếp hàng, không thể cùng lọt qua bước kiểm tra lịch
    @Override
    @org.springframework.transaction.annotation.Transactional
    public Transactional createTransactional(Transactional transactionalRequest) {
        long totalDay = validateDate(transactionalRequest.getStartTime(), transactionalRequest.getEndTime());
        checkDateOfPast(transactionalRequest.getStartTime());
        House house = houseRepository.findByIdForUpdate(transactionalRequest.getIdHouse())
                .orElseThrow(() -> new InvalidException("Không tìm thấy nhà"));
        if (!HouseConstant.ACTIVE.equals(house.getStatus())) {
            throw new InvalidException("Nhà này hiện không cho thuê");
        }
        UserDTOResponse userHost = userService.getDetailUser(house.getIdUser());
        if (CommonConstant.INACTIVE.equals(userHost.getStatus())) {
            throw new InvalidException("Bạn không thể thuê căn nhà này bởi vì chủ nhà đã ngừng hoạt động");
        }
        UserDTOResponse userGuest = userService.getDetailUser(transactionalRequest.getIdUserGuest());
        transactionalRequest.setCreatedAt(new Date());
        transactionalRequest.setUpdatedAt(new Date());
        transactionalRequest.setIdHouse(house.getId());
        transactionalRequest.setIdUserHost(userHost.getId());
        transactionalRequest.setIdUserGuest(userGuest.getId());
        transactionalRequest.setFullNameUserGuest(userGuest.getFullName());
        transactionalRequest.setStatus(TransactionalConstant.PROCESSING);
        transactionalRequest.setStartTime(transactionalRequest.getStartTime());
        transactionalRequest.setEndTime(transactionalRequest.getEndTime());
        transactionalRequest.setTotalDay((int) totalDay);
        transactionalRequest.setMonthlyPrice(house.getPrice());
        validateTransactionalProgress(transactionalRequest);

        BigDecimal totalAmount = getTotalAmount(transactionalRequest, TransactionalConstant.CREATE);
        transactionalRequest.setTotalAmountExpected(totalAmount);

        return transactionalRepository.save(transactionalRequest);
    }

    private void checkDateOfPast(Date startTime) {
        if (Objects.isNull(startTime)) return;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date dateWithZeroTime = calendar.getTime();
        if (dateWithZeroTime.compareTo(startTime) > 0) {
            throw new InvalidException("Bạn không thể đặt thuê nhà ở quá khứ");
        }
    }

    private void validateTransactionalProgress(Transactional transactionalRequest) {
        if (transactionalRequest.getIdUserGuest().equals(transactionalRequest.getIdUserHost())) {
            throw new InvalidException("Không thể thuê nhà của chính bạn");
        }
        // Ngày kết thúc là ngày trả nhà (không tính tiền) nên khách sau được nhận nhà ngay ngày đó.
        // So trực tiếp với giá trị lưu trong DB (cùng cách parse ngày) để tránh lệch múi giờ.
        List<Transactional> overlapping = transactionalRepository.getOverlapping(transactionalRequest.getIdHouse(),
                transactionalRequest.getStartTime(), transactionalRequest.getEndTime());
        if (!overlapping.isEmpty()) {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy");
            throw new InvalidException("Đã có người thuê từ ngày: "
                    + simpleDateFormat.format(overlapping.get(0).getStartTime())
                    + " đến ngày: " + simpleDateFormat.format(overlapping.get(0).getEndTime()));
        }
    }

    /** Đã tới ngày trả nhà thì không xác nhận / check in được nữa (tiền sẽ bị tính vượt kỳ thuê). */
    private void requireNotExpired(Transactional transactional) {
        if (!LocalDate.now().isBefore(toLocalDate(transactional.getEndTime()))) {
            throw new InvalidException("Đơn đã quá hạn: kỳ thuê kết thúc ngày "
                    + new SimpleDateFormat("dd/MM/yyyy").format(transactional.getEndTime()));
        }
    }

    private LocalDate toLocalDate(Date date) {
        return Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private long validateDate(Date startDate, Date endDate) {
        long numberDifference = commonService.getDateDifference(startDate, endDate);
        if (numberDifference <= 0) {
            throw new InvalidException("Ngày kết thúc phải lớn hơn ngày bắt đầu");
        }
        return numberDifference;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public Transactional updateTransactional(Long transactionalId, String status) {
        if (TransactionalConstant.CANCELED.equalsIgnoreCase(status)) {
            Transactional transactional = getForUpdate(transactionalId);
            requireStatus(transactional, "Chỉ có thể hủy đơn đang chờ xác nhận hoặc đã xác nhận",
                    TransactionalConstant.PROCESSING, TransactionalConstant.CONFIRM);
            transactional.setStatus(TransactionalConstant.CANCELED);
            transactional.setUpdatedAt(new Date());
            transactional.setCancelReason("By host");
            return transactionalRepository.save(transactional);
        }
        if (TransactionalConstant.CONFIRM.equalsIgnoreCase(status)) {
            Transactional transactional = getForUpdate(transactionalId);
            requireStatus(transactional, "Chỉ có thể xác nhận đơn đang chờ xác nhận",
                    TransactionalConstant.PROCESSING);
            requireNotExpired(transactional);
            transactional.setStatus(TransactionalConstant.CONFIRM);
            transactional.setUpdatedAt(new Date());
            return transactionalRepository.save(transactional);
        }
        if (TransactionalConstant.COMPLETED.equalsIgnoreCase(status)) {
            Transactional transactional = getForUpdate(transactionalId);
            requireStatus(transactional, "Chỉ có thể check out khi đã check in",
                    TransactionalConstant.RENTED);
            transactional.setStatus(TransactionalConstant.COMPLETED);
            transactional.setUpdatedAt(new Date());
            transactional.setCheckOutTime(new Date());
            BigDecimal totalAmount = getTotalAmount(transactional, TransactionalConstant.UPDATE);
            transactional.setTotalAmountActual(totalAmount);
            return transactionalRepository.save(transactional);
        }
        throw new InvalidException("Không có trạng thái này");
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public Transactional checkIn(Long transactionalId, Long userId) {
        userService.requireUserExists(userId);
        Transactional transactional = getForUpdate(transactionalId);
        if (transactional.getIdUserGuest().equals(userId)) {
            requireStatus(transactional, "Chỉ có thể check in khi chủ nhà đã xác nhận",
                    TransactionalConstant.CONFIRM);
            if (LocalDate.now().isBefore(toLocalDate(transactional.getStartTime()))) {
                throw new InvalidException("Chưa đến ngày bắt đầu thuê: "
                        + new SimpleDateFormat("dd/MM/yyyy").format(transactional.getStartTime()));
            }
            requireNotExpired(transactional);
            // Khách trước ở quá ngày trả nhà mà chưa check out: chưa giao nhà cho khách sau được
            if (transactionalRepository.existsByIdHouseAndStatusAndIdNot(transactional.getIdHouse(),
                    TransactionalConstant.RENTED, transactional.getId())) {
                throw new InvalidException("Khách thuê trước chưa trả nhà, vui lòng liên hệ chủ nhà");
            }
            transactional.setUpdatedAt(new Date());
            transactional.setCheckInTime(new Date());
            transactional.setStatus(TransactionalConstant.RENTED);
            return transactionalRepository.save(transactional);
        } else {
            throw new InvalidException("Bạn không phải người thuê căn nhà này");
        }
    }

    @Override
    public Page<Transactional> getAllTransactionalPage(Pageable pageable) {
        return transactionalRepository.getAllTransactionalPage(pageable);
    }

    @Override
    public Page<Transactional> getAllTransactionalByHouseId(Long houseId, Pageable pageable) {
        return transactionalRepository.getAllTransactionalByHouseId(houseId, pageable);
    }

    @Override
    public Page<TransactionalHistoryUser> getAllTransactionalByUser(Long idUser, Pageable pageable) {
        // Phân trang theo nhà ngay trong DB, rồi chỉ tải nhà và đơn của trang đó
        Page<Long> houseIdPage = transactionalRepository.getHouseIdPageByUser(idUser, pageable);
        List<Long> houseIds = houseIdPage.getContent();
        if (houseIds.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, houseIdPage.getTotalElements());
        }
        Map<Long, House> houseById = houseRepository.getAllByIdIn(houseIds).stream()
                .collect(Collectors.toMap(House::getId, house -> house));
        Map<Long, List<Transactional>> transactionalsByHouse = transactionalRepository
                .getAllByUserAndHouseIds(idUser, houseIds).stream()
                .collect(Collectors.groupingBy(Transactional::getIdHouse));

        List<TransactionalHistoryUser> content = houseIds.stream()
                .filter(houseById::containsKey)
                .map(id -> new TransactionalHistoryUser(houseById.get(id),
                        transactionalsByHouse.getOrDefault(id, List.of())))
                .toList();
        return new PageImpl<>(content, pageable, houseIdPage.getTotalElements());
    }

    @Override
    public BigDecimal totalMonthly(Long userId, String month, Integer year) {
        boolean isMonthOfYear = checkMonthDate(month);
        if (!isMonthOfYear) return BigDecimal.ZERO;
        // Không truyền năm thì lấy năm hiện tại (giữ tương thích với cách gọi cũ)
        int selectedYear = year != null ? year : Calendar.getInstance().get(Calendar.YEAR);
        List<Transactional> getTotalMonthlyByUserId = transactionalRepository
                .getTotalMonthlyByUserId(month, selectedYear, userId, TransactionalConstant.COMPLETED);
        BigDecimal total = BigDecimal.ZERO;
        for (Transactional transactional : getTotalMonthlyByUserId) {
            if (transactional.getTotalAmountActual() != null) {
                total = total.add(transactional.getTotalAmountActual());
            }
        }
        return total;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public boolean cancelRental(Long transactionalId, Long userId) {
        userService.requireUserExists(userId);
        Transactional transactional = getForUpdate(transactionalId);
        if (!transactional.getIdUserGuest().equals(userId)) {
            throw new InvalidException("Bạn không phải người thuê căn nhà này");
        }
        if (TransactionalConstant.CANCELED.equals(transactional.getStatus())) {
            throw new InvalidException("Bạn đã hủy thuê căn nhà này rồi");
        }
        requireStatus(transactional, "Chỉ có thể hủy đơn đang chờ chủ nhà xác nhận",
                TransactionalConstant.PROCESSING);
        // Chỉ được hủy trong vòng 1 ngày (24 giờ) kể từ lúc đăng ký
        if (transactional.getCreatedAt() != null
                && commonService.getDateDifference(transactional.getCreatedAt(), new Date()) >= 1) {
            throw new InvalidException("Bạn chỉ được phép hủy đơn trong ngày đầu tiên đăng kí");
        }
        try {
            transactional.setStatus(TransactionalConstant.CANCELED);
            transactional.setCancelReason("By user");
            transactional.setUpdatedAt(new Date());
            transactionalRepository.save(transactional);
        } catch (Exception e) {
            throw new InvalidException(e.getMessage());
        }
        return true;
    }

    private void requireStatus(Transactional transactional, String message, String... allowedStatuses) {
        if (!Arrays.asList(allowedStatuses).contains(transactional.getStatus())) {
            throw new InvalidException(message);
        }
    }

    private boolean checkMonthDate(String month) {
        List<String> monthOfYear = Arrays.asList("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12");
        return monthOfYear.contains(month);
    }

    private BigDecimal getTotalAmount(Transactional transactional, String type) {
        // Đơn tạo trước khi có cột monthlyPrice thì dùng giá hiện tại của nhà
        BigDecimal price = transactional.getMonthlyPrice() != null
                ? transactional.getMonthlyPrice()
                : houseService.getDetailHouse(transactional.getIdHouse()).getPrice();
        Date checkoutTime;
        if (TransactionalConstant.CREATE.equals(type)) {
            checkoutTime = transactional.getEndTime();
        } else {
            // Tính tiền tối đa tới ngày trả nhà đã đặt: check out trễ không bị tính thêm ngày ngoài kỳ thuê
            checkoutTime = transactional.getCheckOutTime().after(transactional.getEndTime())
                    ? transactional.getEndTime()
                    : transactional.getCheckOutTime();
        }
        Date startTime = transactional.getStartTime();
        // Số ngày tính tiền khớp với totalDay (endTime - startTime); check-out sớm vẫn tính tối thiểu 1 ngày
        long rentalDays = Math.max(commonService.getDateDifference(startTime, checkoutTime), 1);
        // Giá nhà lưu theo tháng => tiền thuê = giá tháng * số ngày / 30, làm tròn đến đồng.
        // Làm tròn half-up không cần RoundingMode: phần nguyên của (x + 15) / 30 == round(x / 30) với x >= 0
        BigDecimal amount = price.multiply(BigDecimal.valueOf(rentalDays));
        return amount.add(BigDecimal.valueOf(DAYS_PER_MONTH / 2))
                .divideToIntegralValue(BigDecimal.valueOf(DAYS_PER_MONTH))
                .setScale(0);
    }
}
