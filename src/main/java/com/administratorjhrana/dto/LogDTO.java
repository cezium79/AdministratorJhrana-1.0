package com.administratorjhrana.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class LogDTO {
    private String checkpointId;
    private String checkpointName;
    private String timestamp;
    private String routeName;
    private Integer sequenceIndex;
    private Boolean isSequenceCorrect;
    private String scanType;
    private String actionType;
    private String sequenceErrorType;
    private String inputValue;

    @JsonProperty("photo_path")
    private String photoPath;

    private String answer;
    private String roundId;
}
