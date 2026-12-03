package com.uidai.risk.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class InitiateRequest {
    @NotBlank
    @JsonProperty("partner_id")
    private String partnerId;

    @NotBlank
    @JsonProperty("aadhaar_number")
    private String aadhaarNumber;

    @JsonProperty("device_data")
    private String deviceData;

    @NotBlank
    @JsonProperty("callback_url")
    private String callbackUrl;
}