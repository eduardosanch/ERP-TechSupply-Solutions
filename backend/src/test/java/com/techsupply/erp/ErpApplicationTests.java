package com.techsupply.erp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@org.springframework.test.context.ActiveProfiles("postgres")
class ErpApplicationTests extends com.techsupply.erp.PostgresTestSupport {

	@Test
	void contextLoads() {
	}

}
