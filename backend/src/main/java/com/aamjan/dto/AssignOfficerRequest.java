// backend/src/main/java/com/aamjan/dto/AssignOfficerRequest.java
package com.aamjan.dto;

import com.aamjan.model.Grievance;

public class AssignOfficerRequest {

    private Long officerId;
    private Grievance.Priority priority;

    public Long getOfficerId() {
        return officerId;
    }

    public void setOfficerId(Long officerId) {
        this.officerId = officerId;
    }

    public Grievance.Priority getPriority() {
        return priority;
    }

    public void setPriority(Grievance.Priority priority) {
        this.priority = priority;
    }
}
