package com.company.training.modules.learning.service;

import java.time.LocalDate;
import java.util.Map;

public interface ScoreService {
    long award(Long stuId, long points, String way, String detail, LocalDate date);
    long award(Long stuId, long points, String way, String detail);
    long getScore(Long stuId);
    Map<String, Object> summary(Long stuId);
    long zero(Long value);
    String truncate(String value);
}
