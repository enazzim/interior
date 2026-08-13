package com.prodev.interior.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
@RestController
@RequestMapping("/api/files")
public class FileDownloadController {

    @Value("${cloud.aws.s3.bucket:}")
    private String s3Bucket;

    @Value("${cloud.aws.region.static:ap-northeast-2}")
    private String s3Region;

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadFile(
            @RequestParam("url") String fileUrl,
            @RequestParam("filename") String filename,
            HttpServletRequest request) {

        URI uri;
        try {
            uri = new URI(fileUrl);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }

        if (!isAllowedTarget(uri, request)) {
            log.warn("허용되지 않은 다운로드 대상 URL 요청이 차단되었습니다: {}", fileUrl);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            RestTemplate restTemplate = new RestTemplate();
            byte[] fileBytes = restTemplate.getForObject(uri, byte[].class);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            // 파일명 한글 깨짐 방지 인코딩 및 공백 문자 보정
            String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            headers.setContentDisposition(ContentDisposition.builder("attachment").filename(encodedFilename).build());

            return new ResponseEntity<>(fileBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            log.error("파일 다운로드 프록시 중 오류가 발생했습니다: {}", fileUrl, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * SSRF 방지: 우리 S3 버킷 또는 이 서버 자기 자신(로컬 스토리지 모드)이 서빙하는 URL만 허용한다.
     */
    private boolean isAllowedTarget(URI uri, HttpServletRequest request) {
        String scheme = uri.getScheme();
        String host = uri.getHost();
        if (host == null || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
            return false;
        }

        if (s3Bucket != null && !s3Bucket.isBlank()) {
            String s3Host = String.format("%s.s3.%s.amazonaws.com", s3Bucket, s3Region);
            if (host.equalsIgnoreCase(s3Host)) {
                return true;
            }
        }

        return host.equalsIgnoreCase(request.getServerName());
    }
}
