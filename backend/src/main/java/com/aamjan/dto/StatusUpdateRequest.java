package com.aamjan.dto;

import com.aamjan.model.Grievance;

public class StatusUpdateRequest {

    private Grievance.Status status;

    public Grievance.Status getStatus() {
        return status;
    }

    public void setStatus(Grievance.Status status) {
        this.status = status;
    }
}
