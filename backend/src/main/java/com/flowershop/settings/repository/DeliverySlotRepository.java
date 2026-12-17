package com.flowershop.settings.repository;

import com.flowershop.settings.entity.DeliverySlot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeliverySlotRepository extends JpaRepository<DeliverySlot, Long> {

    List<DeliverySlot> findAllByOrderBySortOrderAscStartTimeAsc();
}
