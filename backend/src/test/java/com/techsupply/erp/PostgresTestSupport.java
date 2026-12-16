package com.techsupply.erp;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import java.util.UUID;
/** Solo usar una base dedicada a pruebas. Cada contexto crea un esquema aislado. */
public abstract class PostgresTestSupport {
 private static final String SCHEMA="test_"+UUID.randomUUID().toString().replace("-", "");
 @DynamicPropertySource
 static void postgres(DynamicPropertyRegistry p){
  String url=System.getenv().getOrDefault("TEST_DB_URL","jdbc:postgresql://127.0.0.1:5433/nexus_test");
  p.add("spring.datasource.url",()->url+(url.contains("?")?"&":"?")+"currentSchema="+SCHEMA);
  p.add("spring.datasource.username",()->System.getenv().getOrDefault("TEST_DB_USER","nexus"));
  p.add("spring.datasource.password",()->System.getenv().getOrDefault("TEST_DB_PASSWORD","nexus_local_demo"));
  p.add("spring.flyway.schemas",()->SCHEMA);
  p.add("spring.flyway.default-schema",()->SCHEMA);
  p.add("app.demo.enabled",()->true);
 }
}
