package com.graduationwork.back_end.receipt.service;

import com.graduationwork.back_end.receipt.model.Item;
import com.graduationwork.back_end.receipt.model.*;
import com.graduationwork.back_end.receipt.repository.ItemRepository;
import com.graduationwork.back_end.receipt.repository.UsedRepository;
import com.graduationwork.back_end.receipt.repository.WastedRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
public class ItemService {
    private final ItemRepository itemRepository;
    private final UsedRepository usedRepository;
    private final WastedRepository wastedRepository;

    public ItemService(ItemRepository itemRepository, UsedRepository usedRepository, WastedRepository wastedRepository) {
        this.itemRepository = itemRepository;
        this.usedRepository = usedRepository;
        this.wastedRepository = wastedRepository;
    }

    @Transactional
    public Item updateItemStatus(Long itemId, ItemStatus newStatus, Long userId) {
        Optional<Item> optionalItem = itemRepository.findById(itemId);
        if (optionalItem.isEmpty()) {
            throw new RuntimeException("해당 ID의 아이템을 찾을 수 없습니다.");
        }

        Item item = optionalItem.get();
        ItemStatus previousStatus = item.getStatus();

        // ✅ 상태 변경이 발생한 경우만 업데이트 진행
        if (previousStatus != newStatus) {
            item.setStatus(newStatus);
            itemRepository.save(item);

            // ✅ "사용"으로 변경 시 used 테이블에 저장
            if (newStatus == ItemStatus.사용) {
                Used used = new Used(userId, item.getName(), item.getCategory());
                usedRepository.save(used);
            }
            // ✅ "버림"으로 변경 시 wasted 테이블에 저장
            else if (newStatus == ItemStatus.버림) {
                Wasted wasted = new Wasted(userId, item.getName(), item.getCategory());
                wastedRepository.save(wasted);
            }
        }


        return item;
    }
}
