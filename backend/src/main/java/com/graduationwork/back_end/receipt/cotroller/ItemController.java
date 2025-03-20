package com.graduationwork.back_end.receipt.cotroller;

import com.graduationwork.back_end.receipt.dto.*;
import com.graduationwork.back_end.receipt.model.Item;
import com.graduationwork.back_end.receipt.model.ItemStatus;
import com.graduationwork.back_end.receipt.model.Receipt;
import com.graduationwork.back_end.receipt.repository.ItemRepository;
import com.graduationwork.back_end.receipt.repository.ReceiptRepository;
import com.graduationwork.back_end.receipt.repository.UsedRepository;
import com.graduationwork.back_end.receipt.repository.WastedRepository;
import com.graduationwork.back_end.receipt.service.ItemService;
import com.graduationwork.back_end.user.User;
import com.graduationwork.back_end.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/item")
public class ItemController {

    private final ItemService itemService;

    @Autowired
    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @Autowired
    private ReceiptRepository receiptRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private UserRepository userRepository;


    @Autowired
    private UsedRepository usedRepository;

    @Autowired
    private WastedRepository wastedRepository;

    /**
     * 사용자가 최종 수정한 상품 정보를 받아 해당 Receipt에 연결된 Item DB 저장
     */
    @PostMapping("/save")
    public ResponseEntity<?> saveItems(@RequestBody FinalizeItemsRequest request) {
        Receipt receipt = receiptRepository.findById(request.getReceiptId())
                .orElseThrow(() -> new RuntimeException("해당 영수증을 찾을 수 없습니다."));

        // userId를 이용해 User 조회
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("해당 사용자를 찾을 수 없습니다."));

        List<Item> savedItems = new ArrayList<>();
        request.getItems().forEach(dto -> {
            Item item = new Item();
            item.setReceipt(receipt);
            item.setUser(user);
            item.setName(dto.getProductName());
            item.setCategory(dto.getCategory());
            item.setStatus(ItemStatus.보관중);
            if (dto.getExpirationDate() != null && !dto.getExpirationDate().isEmpty()) {
                item.setExpirationDate(LocalDate.parse(dto.getExpirationDate()));
            }
            savedItems.add(itemRepository.save(item));
        });

        // 🔥 DTO 변환 후 반환
        List<ItemDto> responseDto = savedItems.stream()
                .map(ItemDto::new)
                .toList();

        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/storage")
    public ResponseEntity<List<ItemDto>> getStorageItems(@RequestParam("userId") Long userId) {
        List<Item> items = itemRepository.findByStatusAndReceipt_User_Id(ItemStatus.보관중, userId);
        List<ItemDto> responseDto = items.stream()
                .map(ItemDto::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDto);
    }
    @PutMapping("/status")
    public ResponseEntity<?> updateItemStatus(@RequestBody UpdateItemStatusRequest request) {
        try {
            // ✅ ItemService를 사용하여 상태 변경 및 used/wasted 테이블 업데이트
            Item updatedItem = itemService.updateItemStatus(request.getItemId(), ItemStatus.valueOf(request.getStatus()), request.getUserId());
            return ResponseEntity.ok(new ItemDto(updatedItem));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

        }
    }

    // 영수증 없이 직접 물품을 추가하는 API - POST /item/direct-add
    @PostMapping("/direct-add")
    public ResponseEntity<?> addItemsDirectly(@RequestBody ManualAddItemsRequest request) {
        // 1. 사용자 조회
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("해당 사용자를 찾을 수 없습니다."));

        // 2. 수동 등록용 Receipt 생성 (영수증 이미지/텍스트는 없음)
        Receipt receipt = new Receipt();
        receipt.setUser(user);
        receipt.setReceiptImage("");  // 🔥 빈 문자열로 설정하여 null 방지
        receipt.setReceiptText("Manual entry");
        Receipt savedReceipt = receiptRepository.save(receipt);

        // 3. 요청 받은 Item 정보를 기반으로 Item 생성 및 저장
        List<Item> savedItems = new ArrayList<>();
        for (ItemRequestDto dto : request.getItems()) {
            Item item = new Item();
            item.setUser(user);  // ✅ 반드시 user 설정
            item.setReceipt(savedReceipt);
            item.setName(dto.getProductName());
            item.setCategory(dto.getCategory());
            item.setStatus(ItemStatus.보관중);
            if (dto.getExpirationDate() != null && !dto.getExpirationDate().isEmpty()) {
                item.setExpirationDate(LocalDate.parse(dto.getExpirationDate()));
            }
            savedItems.add(itemRepository.save(item));
        }

        // 4. 저장된 Item을 DTO로 변환하여 반환
        List<ItemDto> responseDto = savedItems.stream()
                .map(ItemDto::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDto);
    }

    // 특정 날짜에 유통기한이 만료되는 식재료 조회
    @GetMapping("/expiring")
    public ResponseEntity<List<ItemDto>> getItemsExpiringOnDate(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        List<Item> items = itemRepository.findByExpirationDate(date);

        // Item → ItemDto 변환
        List<ItemDto> response = items.stream()
                .map(ItemDto::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    // 특정 월에 유통기한이 만료되는 날짜 목록 조회
    @GetMapping("/expiring-dates")
    public ResponseEntity<List<String>> getExpiringDatesByMonth(
            @RequestParam("year") int year, @RequestParam("month") int month) {

        List<LocalDate> dates = itemRepository.findDistinctExpirationDates(year, month);
        List<String> formattedDates = dates.stream()
                .map(LocalDate::toString)
                .collect(Collectors.toList());

        return ResponseEntity.ok(formattedDates);
    }
}
