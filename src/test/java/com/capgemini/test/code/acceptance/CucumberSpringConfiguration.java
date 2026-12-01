package com.capgemini.test.code.acceptance;

import com.capgemini.test.code.clients.ExternalServices;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CucumberSpringConfiguration {
  @MockBean ExternalServices.DniValidator dniValidator;
  @MockBean ExternalServices.Notifier notifier;
}
