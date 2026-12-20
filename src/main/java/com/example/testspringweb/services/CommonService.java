package com.example.testspringweb.services;

import com.example.testspringweb.exption.InvalidException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CommonService {

    /**
     * Ném InvalidException nếu có lỗi validation, để GlobalExceptionHandler trả về
     * cùng định dạng {message, fieldError} như các lỗi khác (frontend đọc error.error.message).
     */
    public void validateInput(BindingResult errors) {
        if (errors.hasErrors()) {
            Map<String, String> map = new LinkedHashMap<>();
            List<FieldError> list = errors.getFieldErrors();
            for (FieldError fieldError : list) {
                map.put(fieldError.getField(), fieldError.getDefaultMessage());
            }
            throw new InvalidException(String.join("; ", map.values()), map);
        }
    }

    public long getDateDifference(Date startDate, Date endDate) {
        long diffInMillis = endDate.getTime() - startDate.getTime();
        long diffInDays = diffInMillis / (24 * 60 * 60 * 1000);
        return diffInDays;
    }
}
