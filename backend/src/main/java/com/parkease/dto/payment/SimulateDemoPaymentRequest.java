package com.parkease.dto.payment;

import jakarta.validation.constraints.NotNull;

public record SimulateDemoPaymentRequest(@NotNull DemoPaymentOutcome outcome) {
}
