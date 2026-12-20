package com.devsu.demo.account.application.dto;

import com.devsu.demo.account.domain.model.Movement;
import java.util.List;

public record MovementPage(int page, int size, long totalItems, List<Movement> items) {
}
