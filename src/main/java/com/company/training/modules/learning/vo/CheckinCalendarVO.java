package com.company.training.modules.learning.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckinCalendarVO {
    private String month;
    private List<String> checkedDates;
    private int streak;
    private boolean todayChecked;
}
