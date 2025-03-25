package com.graduationwork.back_end.receipt.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.graduationwork.back_end.receipt.ReceiptOcr;
import com.graduationwork.back_end.receipt.dto.PredictedItemDto;
import com.graduationwork.back_end.receipt.model.Receipt;
import com.graduationwork.back_end.receipt.repository.ReceiptRepository;
import com.graduationwork.back_end.user.User;
import com.graduationwork.back_end.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.*;

@Slf4j
@Service
public class ReceiptService {

    @Autowired
    private ReceiptRepository receiptRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReceiptOcr receiptOcr;

    @Value("${file.upload-dir:uploads/}")
    private String uploadDir;

    private static final Set<String> BLOCKED_WORDS = Set.of(
            "증정", "사은품", "행사", "할인", "쿠폰", "이벤트", "덤", "1+1", "세일", "무료" , "개" , "감사" , "합니다" ,"입", "도", "통"
    );

    public List<PredictedItemDto> processAndPredict(MultipartFile file, Long userId) throws IOException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 ID의 사용자를 찾을 수 없습니다: " + userId));

        String imagePath = saveImage(file);

        File savedFile = new File(imagePath);
        String ocrText = receiptOcr.extractTextFromImage(savedFile);

        log.debug("OCR에서 추출한 텍스트: {}", ocrText);

        Receipt receipt = new Receipt();
        receipt.setUser(user);
        receipt.setReceiptImage(imagePath);
        receipt.setReceiptText(ocrText);
        Receipt savedReceipt = receiptRepository.save(receipt);

        List<String> originalNames = parseProductNames(ocrText);
        log.debug("OCR 파싱 결과 원본 상품명 목록: {}", originalNames);

        List<PredictedItemDto> predictedItems = new ArrayList<>();
        for (String originalName : originalNames) {
            String cleanedName = cleanProductName(originalName);
            if (cleanedName.isBlank()) continue;

            String predictedCategory = predictCategory(cleanedName);
            log.debug("상품명 처리: 원본='{}' → 후처리='{}' → 예측카테고리='{}'", originalName, cleanedName, predictedCategory);

            predictedItems.add(new PredictedItemDto(savedReceipt.getId(), cleanedName, predictedCategory));
        }

        return predictedItems;
    }

    private String saveImage(MultipartFile file) throws IOException {
        String userHome = System.getProperty("user.home");
        String uploadPath = userHome + File.separator + "uploads";

        File uploadDirectory = new File(uploadPath);
        if (!uploadDirectory.exists()) {
            boolean isCreated = uploadDirectory.mkdirs();
            if (!isCreated) {
                throw new IOException("파일 저장 디렉토리 생성 실패: " + uploadDirectory.getAbsolutePath());
            }
        }

        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        String filePath = uploadDirectory + File.separator + fileName;

        File destFile = new File(filePath);
        file.transferTo(destFile);

        log.info("파일 저장 경로: {}", destFile.getAbsolutePath());
        return destFile.getAbsolutePath();
    }

    public List<String> parseProductNames(String ocrResponseJson) {
        List<String> productNames = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        try {
            JsonNode root = mapper.readTree(ocrResponseJson);
            JsonNode images = root.path("images");
            if (images.isArray()) {
                for (JsonNode image : images) {
                    JsonNode receipt = image.path("receipt");
                    JsonNode result = receipt.path("result");
                    JsonNode subResults = result.path("subResults");
                    if (subResults.isArray()) {
                        for (JsonNode subResult : subResults) {
                            JsonNode items = subResult.path("items");
                            if (items.isArray()) {
                                for (JsonNode item : items) {
                                    try {
                                        String name = item.path("name").path("text").asText(null);
                                        if (name != null && !name.isEmpty()) {
                                            productNames.add(name);
                                        }
                                    } catch (Exception e) {
                                        log.warn("❗ OCR 항목 파싱 실패: {}", e.getMessage());
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("❗ OCR JSON 파싱 오류", e);
        }

        return productNames;
    }

    private String cleanProductName(String rawText) {
        if (rawText == null || rawText.isBlank()) return "";

        // 1. 괄호나 중괄호 안의 내용 제거: (내용), {내용}, [내용]
        String cleaned = rawText.replaceAll("[\\(\\{\\[].*?[\\)\\}\\]]", "");

        // 2. 닫는 괄호나 중괄호 다음 문자 제거: ex) '롯데)초코바' → '초코바'
        cleaned = cleaned.replaceAll("[^)\\}\\s]*[)\\}]", "");

        // 3. 특수문자 (예: *, ], 등) 제거
        cleaned = cleaned.replaceAll("[^가-힣0-9\\s]", "");

        // 4. 숫자 제거
        cleaned = cleaned.replaceAll("[0-9]", "");

        // 5. 영어 제거
        cleaned = cleaned.replaceAll("[a-zA-Z]", "");

        // 6. 공백 정리
        cleaned = cleaned.trim().replaceAll("\\s{2,}", " ");

        // 한 글자 단어 필터링 (삼, 수 등 단독으로 의미 없는 경우)
        if (cleaned.length() < 2) return "";


        // 7. 블록된 단어 제거
        for (String blocked : BLOCKED_WORDS) {
            if (cleaned.contains(blocked)) return "";
        }

        return cleaned;
    }





    private String predictCategory(String productName) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            String predictUrl = "http://127.0.0.1:5000/predict";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, List<String>> requestBody = new HashMap<>();
            requestBody.put("text", Collections.singletonList(productName));

            HttpEntity<Map<String, List<String>>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(predictUrl, entity, Map.class);

            log.debug("🔹 /predict API 응답: {}", response.getBody());

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                if (response.getBody().containsKey("category")) {
                    return response.getBody().get("category").toString();
                } else if (response.getBody().containsKey("predictions")) {
                    Object predictionsObj = response.getBody().get("predictions");
                    if (predictionsObj instanceof Map predictions) {
                        if (predictions.containsKey(productName)) {
                            return predictions.get(productName).toString();
                        } else {
                            for (Object key : predictions.keySet()) {
                                if (key.toString().contains(productName) || productName.contains(key.toString())) {
                                    return predictions.get(key).toString();
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("❗ /predict API 호출 실패", e);
        }
        return "미분류";
    }
}
