package com.company.training.modules.information.vo;

import com.company.training.modules.information.entity.Information;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class InformationVO extends Information {
    private String teaName;
}
