package com.akkda.eat.api.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
public class OrderCreateRequest {

    @NotBlank(message = "Pickup address is required")
    private String pickupAddress;

    private String pickupInstructions;

    @NotNull(message = "Pickup time is required")
    private LocalDateTime pickupTime;

    private String notes;

    @Builder
    public OrderCreateRequest(String pickupAddress, String pickupInstructions, LocalDateTime pickupTime, String notes) {
        this.pickupAddress = pickupAddress;
        this.pickupInstructions = pickupInstructions;
        this.pickupTime = pickupTime;
        this.notes = notes;
    }
}
