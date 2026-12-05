package com.insurance.claims.dto;

import javax.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class ClaimStatusRequest {

    @NotBlank
    private String status;

    private String remarks;

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
    
    

}