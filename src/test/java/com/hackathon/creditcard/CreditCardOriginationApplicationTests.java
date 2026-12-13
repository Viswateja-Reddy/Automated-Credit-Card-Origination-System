package com.hackathon.creditcard;

import com.hackathon.creditcard.integration.CardIssuanceService;
import com.hackathon.creditcard.repository.ApplicationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = {
        "spring.autoconfigure.exclude="
                + "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,"
                + "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration"
})
class CreditCardOriginationApplicationTests {

    @MockitoBean
    private ApplicationRepository applicationRepository;

    @MockitoBean
    private CardIssuanceService cardIssuanceService;

    @Test
    void contextLoads() {
    }
}
