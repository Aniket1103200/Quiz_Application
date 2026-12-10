package com.quiz.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.quiz.config.ModelMapperConfig;
import com.quiz.dao.UserDao;
import com.quiz.dto.request.LoginRequestDto;
import com.quiz.dto.request.RegisterUserRequestDto;
import com.quiz.entity.User;
import com.quiz.entity.enums.Role;
import com.quiz.exception.customException.QuizApplicationException;
import com.quiz.service.implementation.userServiceImplementation;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

/** Unit tests for registration, login and password hashing (no database needed). */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

	private static final String PASSWORD = "Secret@123";

	@Mock
	private UserDao userDao;

	@Spy
	private ModelMapper mapper = new ModelMapperConfig().modelMapper();

	@Spy
	private PasswordEncoder encoder = new BCryptPasswordEncoder();

	@InjectMocks
	private userServiceImplementation service;

	private RegisterUserRequestDto newUser() {
		return new RegisterUserRequestDto("Test Student", "student@example.com", PASSWORD, Role.STUDENT,
				LocalDate.of(2002, 1, 1));
	}

	@Test
	void registerStoresHashNotPlainPassword() {
		when(userDao.findByEmail("student@example.com")).thenReturn(Optional.empty());
		when(userDao.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

		service.registerUser(newUser());

		ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
		verify(userDao).save(saved.capture());
		String stored = saved.getValue().getPassword();
		assertNotEquals(PASSWORD, stored);
		assertTrue(encoder.matches(PASSWORD, stored));
	}

	@Test
	void registerRejectsDuplicateEmail() {
		when(userDao.findByEmail("student@example.com")).thenReturn(Optional.of(new User()));

		assertThrows(QuizApplicationException.class, () -> service.registerUser(newUser()));
		verify(userDao, never()).save(any());
	}

	@Test
	void loginWorksWithHashedPassword() {
		User stored = new User();
		stored.setId(1L);
		stored.setEmail("student@example.com");
		stored.setPassword(encoder.encode(PASSWORD));
		when(userDao.findByEmail("student@example.com")).thenReturn(Optional.of(stored));

		assertEquals(202, service.LoginUser(new LoginRequestDto("student@example.com", PASSWORD))
				.getStatusCode().value());
		assertThrows(QuizApplicationException.class,
				() -> service.LoginUser(new LoginRequestDto("student@example.com", "Wrong@1234")));
	}

	@Test
	void passwordRuleAcceptsStrongAndRejectsWeakPasswords() {
		Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

		assertTrue(validator.validateProperty(newUser(), "password").isEmpty());

		RegisterUserRequestDto weak = newUser();
		weak.setPassword("abc");
		assertFalse(validator.validateProperty(weak, "password").isEmpty());
	}
}
