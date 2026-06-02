package com.smartledger.app.ui;

import java.util.LinkedHashMap;
import java.util.Map;

public class StatsSummary {
    public long totalCents;
    public final Map<String, Long> categoryTotals = new LinkedHashMap<>();
    public final Map<String, Long> ledgerTotals = new LinkedHashMap<>();
}
