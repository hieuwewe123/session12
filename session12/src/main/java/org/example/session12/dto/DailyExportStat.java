package org.example.session12.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DailyExportStat {
    private Long supplyId;
    private String supplyName;
    private Integer totalExportQuantity;
}
