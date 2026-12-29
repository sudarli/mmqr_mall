package com.mmqr.repository;

import com.mmqr.entity.PinDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PinDeliveryRepository extends JpaRepository<PinDelivery, Long> {

    List<PinDelivery> findByOrderId(Long orderId);
    void deleteByOrderId(Long orderId);
}
