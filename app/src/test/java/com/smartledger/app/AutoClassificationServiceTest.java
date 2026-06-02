package com.smartledger.app;

import com.smartledger.app.data.CategoryRule;
import com.smartledger.app.data.MatchField;
import com.smartledger.app.data.MatchType;
import com.smartledger.app.service.AutoClassificationService;

import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class AutoClassificationServiceTest {
    @Test
    public void findMatchingRule_prefersEqualsBeforeContains() {
        CategoryRule contains = rule(1, MatchType.CONTAINS, "星巴克", 101);
        CategoryRule equals = rule(2, MatchType.EQUALS, "星巴克臻选", 102);

        CategoryRule result = new AutoClassificationService()
                .findMatchingRule(Arrays.asList(contains, equals), "星巴克臻选", "");

        assertEquals(102, result.categoryId);
    }

    @Test
    public void findMatchingRule_returnsContainsMatch() {
        CategoryRule didi = rule(1, MatchType.CONTAINS, "滴滴", 201);

        CategoryRule result = new AutoClassificationService()
                .findMatchingRule(Arrays.asList(didi), "滴滴出行", "");

        assertEquals(201, result.categoryId);
    }

    @Test
    public void findMatchingRule_returnsNullWhenNoMatch() {
        CategoryRule didi = rule(1, MatchType.CONTAINS, "滴滴", 201);

        CategoryRule result = new AutoClassificationService()
                .findMatchingRule(Arrays.asList(didi), "学校食堂", "");

        assertNull(result);
    }

    @Test
    public void findMatchingRule_noteRulesHavePriority() {
        CategoryRule merchantRule = rule(1, MatchType.CONTAINS, MatchField.MERCHANT, "美团", 301);
        CategoryRule noteRule = rule(2, MatchType.CONTAINS, MatchField.NOTE, "电影", 302);

        CategoryRule result = new AutoClassificationService()
                .findMatchingRule(Arrays.asList(merchantRule, noteRule), "美团", "电影票");

        assertEquals(302, result.categoryId);
    }

    private CategoryRule rule(long id, String matchType, String keyword, long categoryId) {
        return rule(id, matchType, MatchField.MERCHANT, keyword, categoryId);
    }

    private CategoryRule rule(long id, String matchType, String matchField, String keyword, long categoryId) {
        CategoryRule rule = new CategoryRule();
        rule.id = id;
        rule.matchType = matchType;
        rule.matchField = matchField;
        rule.keyword = keyword;
        rule.categoryId = categoryId;
        rule.enabled = true;
        return rule;
    }
}
