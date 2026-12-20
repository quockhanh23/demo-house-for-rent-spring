package com.example.testspringweb.controller;


import com.example.testspringweb.common.CommonUtils;
import com.example.testspringweb.dto.imgbb.ImgbbResponse;
import com.example.testspringweb.exption.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class UploadImageController {

    private final RestTemplate restTemplate;

    @PostMapping("/uploadImageToImgbb")
    public ResponseEntity<Object> uploadImageToImgbb(@RequestParam("file") MultipartFile image) throws IOException {
        String API_KEY = "60240f7e1353fc707e7b77994b1bcd81";
        String url = "https://api.imgbb.com/1/upload?key=" + API_KEY;

        // ✅ 1. Ghi MultipartFile ra file tạm
        File tempFile = File.createTempFile("upload-", image.getOriginalFilename());
        ResponseEntity<String> response;
        try {
            image.transferTo(tempFile); // chuyển dữ liệu từ MultipartFile vào temp file

            // ✅ 2. Chuẩn bị multipart body gửi đến imgbb
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("image", new FileSystemResource(tempFile));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            response = restTemplate.exchange(
                    url, HttpMethod.POST, requestEntity, String.class
            );
        } catch (RestClientResponseException e) {
            throw new ExternalServiceException(imgbbErrorMessage(e), e);
        } catch (ResourceAccessException e) {
            // Mất mạng, timeout, DNS...: không tới được imgbb
            throw new ExternalServiceException("Không kết nối được tới dịch vụ lưu ảnh, vui lòng thử lại sau", e);
        } finally {
            // ✅ 3. Luôn xóa file tạm, kể cả khi upload lỗi
            tempFile.delete();
        }
        ImgbbResponse readValue = CommonUtils.intObjectMapper().readValue(response.getBody(), ImgbbResponse.class);
        return ResponseEntity.ok(readValue.getData().getDisplay_url());
    }

    private String imgbbErrorMessage(RestClientResponseException e) {
        String body = e.getResponseBodyAsString().toLowerCase();
        if (body.contains("maintenance")) {
            return "Dịch vụ lưu ảnh đang bảo trì, vui lòng thử lại sau";
        }
        if (e.getStatusCode().is4xxClientError()) {
            return "Dịch vụ lưu ảnh không nhận ảnh này, vui lòng chọn ảnh khác";
        }
        return "Dịch vụ lưu ảnh đang gặp sự cố, vui lòng thử lại sau";
    }
}
