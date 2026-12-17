package com.flowershop.settings.service;

import com.flowershop.common.ApiException;
import com.flowershop.common.ShopTime;
import com.flowershop.settings.dto.SlotRequest;
import com.flowershop.settings.dto.SlotResponse;
import com.flowershop.settings.entity.DeliverySlot;
import com.flowershop.settings.repository.DeliverySlotRepository;
import com.flowershop.shop.dto.AvailableSlotResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class DeliverySlotService {
    private final DeliverySlotRepository slots;
    private final ShopTime time;

    public DeliverySlotService(DeliverySlotRepository slots, ShopTime time) {
        this.slots = slots;
        this.time = time;
    }

    public List<AvailableSlotResponse> findAvailable(LocalDate date) {
        if (date.isBefore(time.today()))
            throw ApiException.badRequest("DATE_IN_PAST", "សូមជ្រើសរើសថ្ងៃនេះ ឬថ្ងៃបន្ទាប់");
        return slots.findAllByOrderBySortOrderAscStartTimeAsc().stream()
                .filter(s -> s.isAvailable(date, time.now()))
                .map(s -> new AvailableSlotResponse(s.getId(), s.getName(), s.getStartTime(), s.getEndTime()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SlotResponse> findAll() {
        return slots.findAllByOrderBySortOrderAscStartTimeAsc().stream().map(SlotResponse::of).toList();
    }

    @Transactional
    public SlotResponse add(SlotRequest req) {
        return save(new DeliverySlot(), req);
    }

    @Transactional
    public SlotResponse update(long id, SlotRequest req) {
        return save(slots.findById(id).orElseThrow(() -> ApiException.notFound("ម៉ោងដឹកជញ្ជូន")), req);
    }

    private SlotResponse save(DeliverySlot slot, SlotRequest req) {
        if (!req.endTime().isAfter(req.startTime()))
            throw ApiException.badRequest("INVALID_TIME", "ម៉ោងបញ្ចប់ត្រូវតែក្រោយម៉ោងចាប់ផ្តើម");
        slot.update(req);
        return SlotResponse.of(slots.saveAndFlush(slot));
    }
}
