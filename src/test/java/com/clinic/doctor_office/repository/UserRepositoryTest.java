package com.clinic.doctor_office.repository;

import com.clinic.doctor_office.domain.Role;
import com.clinic.doctor_office.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository underTest;

    @Test
    void itShouldCheckIfUserExistsByUsername() {

        // given
        User user = User.builder()
                .username("said")
                .passwordHash("saidghhshsg")
                .fullName("ghoul")
                .role(Role.DOCTOR)
                .build();

        underTest.save(user);

        // when
        boolean exists = underTest.existsByUsername("ali");

        // then
        assertThat(exists).isTrue();
    }
}