package com.translink.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class OwnerDtos {

    public static class CreateOwnerRequest {
        @NotBlank(message = "Owner code is required")
        @Size(max = 20, message = "Owner code must not exceed 20 characters")
        private String ownerCode;

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        private String name;

        private String ownerType;
        private String contactPerson;

        @Email(message = "Invalid email format")
        private String email;

        private String phone;
        private String ownershipType;

        @Size(max = 15, message = "GSTIN must not exceed 15 characters")
        private String gstin;

        @Size(max = 10, message = "PAN must not exceed 10 characters")
        private String pan;

        private String address;

        public CreateOwnerRequest() {}

        public String getOwnerCode() { return ownerCode; }
        public void setOwnerCode(String ownerCode) { this.ownerCode = ownerCode; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getOwnerType() { return ownerType; }
        public void setOwnerType(String ownerType) { this.ownerType = ownerType; }

        public String getContactPerson() { return contactPerson; }
        public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public String getOwnershipType() { return ownershipType; }
        public void setOwnershipType(String ownershipType) { this.ownershipType = ownershipType; }

        public String getGstin() { return gstin; }
        public void setGstin(String gstin) { this.gstin = gstin; }

        public String getPan() { return pan; }
        public void setPan(String pan) { this.pan = pan; }

        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
    }

    public static class UpdateOwnerRequest {
        private String name;
        private String ownerType;
        private String contactPerson;

        @Email(message = "Invalid email format")
        private String email;

        private String phone;
        private String ownershipType;
        private String gstin;
        private String pan;
        private String address;
        private Boolean isActive;

        public UpdateOwnerRequest() {}

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getOwnerType() { return ownerType; }
        public void setOwnerType(String ownerType) { this.ownerType = ownerType; }

        public String getContactPerson() { return contactPerson; }
        public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public String getOwnershipType() { return ownershipType; }
        public void setOwnershipType(String ownershipType) { this.ownershipType = ownershipType; }

        public String getGstin() { return gstin; }
        public void setGstin(String gstin) { this.gstin = gstin; }

        public String getPan() { return pan; }
        public void setPan(String pan) { this.pan = pan; }

        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }

        public Boolean getIsActive() { return isActive; }
        public void setIsActive(Boolean active) { isActive = active; }
    }
}
