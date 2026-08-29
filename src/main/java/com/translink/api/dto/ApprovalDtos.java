package com.translink.api.dto;

import jakarta.validation.constraints.NotBlank;

public class ApprovalDtos {

    public static class ApprovalActionRequest {
        @NotBlank(message = "Action is required")
        private String action; // APPROVE | REJECT | CHANGES_REQUESTED

        private String comment;

        public ApprovalActionRequest() {}

        public String getAction() { return action; }
        public void setAction(String action) { this.action = action; }

        public String getComment() { return comment; }
        public void setComment(String comment) { this.comment = comment; }
    }
}
