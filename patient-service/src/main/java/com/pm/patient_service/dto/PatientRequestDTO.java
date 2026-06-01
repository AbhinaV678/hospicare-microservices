package com.pm.patient_service.dto;

import org.springframework.validation.annotation.Validated;

import com.pm.patient_service.dto.validators.CreatePatientValidationGroup;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;

public class PatientRequestDTO {

	//if no group name is mentioned then the fields to be validated fall under - Default.class
	//here -- name , email , address , dateOfBirth fall under Default.class
	//hence these 4 fields will be validated when Default.class is mentioned in the PatientController.java -- when -> @Validated({Default.class}) is mentioned
	@NotBlank(message = "Name is required")
	  @Size(max = 100, message = "Name cannot exceed 100 characters")
	  private String name;
	
	@NotBlank(message = "Email is required")
	@Email(message = "Email should be valid")
	private String email;
	
	@NotBlank(message = "Address is required")
	  private String address;
	
	@NotBlank(message = "Date of birth is required")
	  private String dateOfBirth;

	//But registeredDate will only be validated when its provided group name i.e CreatePatientValidationGroup.class is mentioned -> @Validated({CreatePatientValidationGroup.class})
	@NotBlank(groups= CreatePatientValidationGroup.class, message = "Registered date is required")
	  private String registeredDate;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(String dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}

	public String getRegisteredDate() {
		return registeredDate;
	}

	public void setRegisteredDate(String registeredDate) {
		this.registeredDate = registeredDate;
	}
	  
	  
	  
}
