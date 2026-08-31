package com.administratorjhrana.dto;

import lombok.Data;
import java.util.List;

@Data
public class ViolationDTO {
    private String type;
    private String description;
    private String severity;
    private List<String> imageUrls;
    private String detectedAt;
    private String roundId;
}
