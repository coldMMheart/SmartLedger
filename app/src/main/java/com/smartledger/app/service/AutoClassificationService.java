package com.smartledger.app.service;

import com.smartledger.app.data.CategoryRule;
import com.smartledger.app.data.MatchField;
import com.smartledger.app.data.MatchType;

import java.util.List;

public class AutoClassificationService {
    public CategoryRule findMatchingRule(List<CategoryRule> rules, String merchantName, String note) {
        if (note != null && !note.trim().isEmpty()) {
            CategoryRule noteRule = findByField(rules, note, MatchField.NOTE);
            if (noteRule != null) {
                return noteRule;
            }
        }

        return findByField(rules, merchantName, MatchField.MERCHANT);
    }

    private CategoryRule findByField(List<CategoryRule> rules, String value, String matchField) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        String normalizedValue = value.trim().toLowerCase();

        for (CategoryRule rule : rules) {
            if (rule.enabled
                    && matchField.equals(normalizedMatchField(rule.matchField))
                    && MatchType.EQUALS.equals(rule.matchType)
                    && normalizedValue.equals(normalize(rule.keyword))) {
                return rule;
            }
        }

        for (CategoryRule rule : rules) {
            if (rule.enabled
                    && matchField.equals(normalizedMatchField(rule.matchField))
                    && MatchType.CONTAINS.equals(rule.matchType)
                    && normalizedValue.contains(normalize(rule.keyword))) {
                return rule;
            }
        }

        return null;
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }

    private String normalizedMatchField(String matchField) {
        return MatchField.NOTE.equals(matchField) ? MatchField.NOTE : MatchField.MERCHANT;
    }
}
