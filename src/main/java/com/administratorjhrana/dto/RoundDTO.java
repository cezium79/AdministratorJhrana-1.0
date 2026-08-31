package com.administratorjhrana.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class RoundDTO {
    private String roundId;
    private String routeName;
    private String startTime;
    private String endTime;
    private String routeId;
    private List<String> sequenceViolations;
}