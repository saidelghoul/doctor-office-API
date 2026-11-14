package com.clinic.doctor_office;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
class DoctorOfficeApplicationTests {

    Calculator underTest = new Calculator();

    @Test
    void contextLoads() {


    }

    @Test
    void itShouldAddTowNumbers() {

        //	given
        int numberOne = 20;
        int numberTow = 30;

        //	 when
        int result = underTest.add(numberOne, numberTow);

        //	 then
        int expected = 51;
        assertThat(result).isEqualTo(expected);

    }

    class Calculator {
        int add(int a, int b) {
            return a + b;
        }
    }


}
