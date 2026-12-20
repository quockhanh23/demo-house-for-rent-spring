package com.example.testspringweb.services.impl;

import com.example.testspringweb.common.ActionNotification;
import com.example.testspringweb.common.NotificationConstant;
import com.example.testspringweb.exption.InvalidException;
import com.example.testspringweb.models.House;
import com.example.testspringweb.models.Notification;
import com.example.testspringweb.repository.NotificationRepository;
import com.example.testspringweb.services.HouseService;
import com.example.testspringweb.services.NotificationService;
import com.example.testspringweb.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    private final HouseService houseService;

    private final UserService userService;


    @Override
    public List<Notification> getAllByIdUserOrderByCreatedAtDesc(Long idUser) {
        List<Notification> notificationList = notificationRepository.getAllByIdUserOrderByCreatedAtDesc(idUser);
        if (CollectionUtils.isEmpty(notificationList)) {
            notificationList = new ArrayList<>();
        }
        return notificationList;
    }

    @Override
    public void createNotification(Long idHouse, Long idUserAction, String actionName, Long idUserSendTo) {
        String action = switch (actionName) {
            case ActionNotification.CREATE_COMMENT -> " đã bình luận căn nhà của bạn";
            case ActionNotification.CREATE_TRANSACTIONAL -> " đã đặt thuê căn nhà của bạn";
            case ActionNotification.CANCEL_TRANSACTIONAL -> " đã hủy thuê căn nhà của bạn";
            case ActionNotification.REPORT -> " đã báo cáo căn nhà của bạn";
            case ActionNotification.REVIEW -> " đã đánh giá căn nhà của bạn";
            default -> throw new InvalidException("Hành động thông báo không hợp lệ: " + actionName);
        };
        String content = userService.getUsername(idUserAction) + action;

        House house = houseService.getDetailHouse(idHouse);
        Notification notification = new Notification();
        notification.setCreatedAt(new Date());
        notification.setIdUser(house.getIdUser());
        notification.setStatus(NotificationConstant.NOT_SEEN);
        notification.setContent(content);
        notification.setAction(actionName);
        notification.setIdHouse(idHouse);
        if (idUserSendTo != null && idUserSendTo != 0 &&ActionNotification.CANCEL_TRANSACTIONAL.equals(actionName)) {
            notification.setContent("Chủ nhà đã hủy thuê căn nhà bạn đã đăng kí thuê");
            notification.setIdUser(idUserSendTo);
        }
        // Chủ nhà tự bình luận / thao tác trên nhà của mình: không tự báo cho chính mình
        if (notification.getIdUser().equals(idUserAction)) return;
        notificationRepository.save(notification);
    }

    @Override
    public void updateNotification(Long idNotification) {
        Optional<Notification> notificationOptional = notificationRepository.findById(idNotification);
        if (notificationOptional.isEmpty()) {
            throw new InvalidException("Không tìm thấy");
        }
        notificationOptional.get().setUpdatedAt(new Date());
        notificationOptional.get().setStatus(NotificationConstant.SEEN);
        notificationRepository.save(notificationOptional.get());
    }

    @Override
    public void updateAllNotification(Long idUser, String status) {
        userService.requireUserExists(idUser);
        notificationRepository.updateAllNotificationByIdUser(idUser, status);
    }
}
