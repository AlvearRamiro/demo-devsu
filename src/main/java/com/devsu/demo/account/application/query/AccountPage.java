package com.devsu.demo.account.application.query;

import com.devsu.demo.account.domain.model.Account;
import java.util.List;

public record AccountPage(int page, int size, long totalItems, List<Account> items) {
}
