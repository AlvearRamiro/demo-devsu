package com.devsu.demo.account.application.query;

import com.devsu.demo.account.domain.model.Movement;
import java.util.List;

public record MovementPage(int page, int size, long totalItems, List<Movement> items) {
}
