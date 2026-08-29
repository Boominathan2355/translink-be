package com.translink.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class DriverDtos {

    public static class CreateDriverRequest {
        @NotBlank(message = "Driver code is required")
        @Size(max = 20, message = "Driver code must not exceed 20 characters")
        private String driverCode;

        @NotBlank(message = "First name is required")
        @Size(max = 50, message = "First name must not exceed 50 characters")
        private String firstName;

        @NotBlank(message = "Last name is required")
        @Size(max = 50, message = "Last name must not exceed 50 characters")
        private String lastName;

        @NotBlank(message = "Mobile number is required")
        @Size(max = 15, message = "Mobile number must not exceed 15 characters")
        private String mobile;

        @Email(message = "Invalid email format")
        private String email;

        @NotBlank(message = "Licence number is required")
        private String licenceNumber;

        private LocalDate licenceIssueDate;
        private LocalDate licenceExpiryDate;
        private String licenceClass;
        private String status;

        public CreateDriverRequest() {}

        public String getDriverCode() { return driverCode; }
        public void setDriverCode(String driverCode) { this.driverCode = driverCode; }

        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }

        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }

        public String getMobile() { return mobile; }
        public void setMobile(String mobile) { this.mobile = mobile; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getLicenceNumber() { return licenceNumber; }
        public void setLicenceNumber(String licenceNumber) { this.licenceNumber = licenceNumber; }

        public LocalDate getLicenceIssueDate() { return licenceIssueDate; }
        public void setLicenceIssueDate(LocalDate licenceIssueDate) { this.licenceIssueDate = licenceIssueDate; }

        public LocalDate getLicenceExpiryDate() { return licenceExpiryDate; }
        public void setLicenceExpiryDate(LocalDate licenceExpiryDate) { this.licenceExpiryDate = licenceExpiryDate; }

        public String getLicenceClass() { return licenceClass; }
        public void setLicenceClass(String licenceClass) { this.licenceClass = licenceClass; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class UpdateDriverRequest {
        private String firstName;
        private String lastName;
        private String mobile;

        @Email(message = "Invalid email format")
        private String email;

        private String licenceNumber;
        private LocalDate licenceIssueDate;
        private LocalDate licenceExpiryDate;
        private String licenceClass;
        private String status;

        public UpdateDriverRequest() {}

        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }

        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }

        public String getMobile() { return mobile; }
        public void setMobile(String mobile) { this.mobile = mobile; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getLicenceNumber() { return licenceNumber; }
        public void setLicenceNumber(String licenceNumber) { this.licenceNumber = licenceNumber; }

        public LocalDate getLicenceIssueDate() { return licenceIssueDate; }
        public void setLicenceIssueDate(LocalDate licenceIssueDate) { this.licenceIssueDate = licenceIssueDate; }

        public LocalDate getLicenceExpiryDate() { return licenceExpiryDate; }
        public void setLicenceExpiryDate(LocalDate licenceExpiryDate) { this.licenceExpiryDate = licenceExpiryDate; }

        public String getLicenceClass() { return licenceClass; }
        public void setLicenceClass(String licenceClass) { this.licenceClass = licenceClass; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class AddDriverDocumentRequest {
        @NotBlank(message = "Document type is required")
        private String type;

        @NotBlank(message = "Document number is required")
        private String documentNumber;

        private LocalDate issuedDate;
        private LocalDate expiryDate;
        private String fileRef;

        public AddDriverDocumentRequest() {}

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public String getDocumentNumber() { return documentNumber; }
        public void setDocumentNumber(String documentNumber) { this.documentNumber = documentNumber; }

        public LocalDate getIssuedDate() { return issuedDate; }
        public void setIssuedDate(LocalDate issuedDate) { this.issuedDate = issuedDate; }

        public LocalDate getExpiryDate() { return expiryDate; }
        public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

        public String getFileRef() { return fileRef; }
        public void setFileRef(String fileRef) { this.fileRef = fileRef; }
    }
}
