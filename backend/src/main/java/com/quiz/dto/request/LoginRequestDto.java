package com.quiz.dto.request;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public class LoginRequestDto {
	@NotBlank(message = "email required")
	@Email(message = "valid email required")
	@NotNull(message = "email cant be null !")
	private String email;
	// the strength rule is checked at registration; login only needs a non-empty password
	@NotBlank(message = "password required")
	@NotNull(message = "password cant be null !")
	private String password;
}
