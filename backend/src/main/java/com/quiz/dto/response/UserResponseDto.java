package com.quiz.dto.response;

import java.time.LocalDate;

import com.quiz.entity.enums.Role;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UserResponseDto {
	private long id;
	
	private String name;
	
	private String email;
	
	private Role role;//Role as in Student or Teacher
	
	private LocalDate dob;
}
