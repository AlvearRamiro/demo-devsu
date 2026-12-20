package com.devsu.demo.report.application.dto;

import java.util.List;

public record CustomerAccounts(String customerName, List<AccountReport> accounts) {

    public CustomerAccounts {
        accounts = List.copyOf(accounts);
    }
}
