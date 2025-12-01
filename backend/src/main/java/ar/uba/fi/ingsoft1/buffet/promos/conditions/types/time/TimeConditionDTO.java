package ar.uba.fi.ingsoft1.buffet.promos.conditions.types.time;

import ar.uba.fi.ingsoft1.buffet.promos.conditions.ConditionDTO;

public class TimeConditionDTO extends ConditionDTO {
    private Integer hour;
    private Integer minute;
    private String operator;

    public Integer getHour() {
        return hour;
    }

    public Integer getMinute() {
        return minute;
    }

    public String getOperator() {
        return operator;
    }
}
