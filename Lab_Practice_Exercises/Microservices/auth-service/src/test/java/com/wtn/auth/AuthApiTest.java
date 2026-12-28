package com.wtn.auth;
import java.nio.file.*;
import java.security.KeyPairGenerator;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterAll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:auth-test;DB_CLOSE_DELAY=-1","spring.datasource.username=sa","spring.datasource.password=","spring.jpa.hibernate.ddl-auto=create-drop","eureka.client.enabled=false","spring.cloud.discovery.enabled=false","payroll.auth.bootstrap-email=admin@example.test","payroll.auth.bootstrap-password=LocalTestOnly123","payroll.auth.issuer=http://localhost:8084","payroll.auth.audience=payroll"})
@AutoConfigureMockMvc
class AuthApiTest {
 static Path privateKey,publicKey;
 static{
  try{
   var generator=KeyPairGenerator.getInstance("RSA");generator.initialize(2048);var pair=generator.generateKeyPair();
   privateKey=Files.createTempFile("payroll-test-private",".pem");publicKey=Files.createTempFile("payroll-test-public",".pem");
   Files.writeString(privateKey,pem("PRIVATE KEY",pair.getPrivate().getEncoded()));Files.writeString(publicKey,pem("PUBLIC KEY",pair.getPublic().getEncoded()));
  }catch(Exception e){throw new ExceptionInInitializerError(e);}
 }
 static String pem(String kind,byte[] encoded){return "-----BEGIN "+kind+"-----\n"+Base64.getMimeEncoder(64,new byte[]{'\n'}).encodeToString(encoded)+"\n-----END "+kind+"-----\n";}
 @DynamicPropertySource static void keys(DynamicPropertyRegistry r){r.add("payroll.auth.private-key",()->privateKey.toUri().toString());r.add("payroll.auth.public-key",()->publicKey.toUri().toString());if("true".equals(System.getenv("PAYROLL_MYSQL_TEST"))){r.add("spring.datasource.url",()->System.getenv("SPRING_DATASOURCE_URL"));r.add("spring.datasource.username",()->System.getenv("SPRING_DATASOURCE_USERNAME"));r.add("spring.datasource.password",()->System.getenv("SPRING_DATASOURCE_PASSWORD"));}}
 @AfterAll static void cleanup()throws Exception{Files.deleteIfExists(privateKey);Files.deleteIfExists(publicKey);}
 @Autowired MockMvc mvc;@Autowired ObjectMapper mapper;@Autowired JwtDecoder decoder;@Autowired UserRepository users;
 String login(String email,String password)throws Exception{
  var result=mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(java.util.Map.of("email",email,"password",password)))).andExpect(status().isOk()).andExpect(header().string("Cache-Control","no-store")).andReturn().getResponse().getContentAsString();
  return mapper.readTree(result).get("accessToken").asText();
 }
 @Test void realSignatureBcryptAndRoleAuthorization()throws Exception{
  String admin=login("admin@example.test","LocalTestOnly123");
  assertEquals("ADMIN",decoder.decode(admin).getClaimAsMap("app_metadata").get("role"));
  assertNotEquals("LocalTestOnly123",users.findByEmail("admin@example.test").orElseThrow().passwordHash);
  mvc.perform(get("/auth/jwks")).andExpect(status().isOk()).andExpect(jsonPath("$.keys[0].kty").value("RSA")).andExpect(jsonPath("$.keys[0].d").doesNotExist());
  mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"admin@example.test\",\"password\":\"incorrect\"}")).andExpect(status().isUnauthorized());
  String input="{\"email\":\"employee@example.test\",\"password\":\"EmployeeTest1234\",\"role\":\"EMPLOYEE\"}";
  mvc.perform(post("/auth/users").contentType(MediaType.APPLICATION_JSON).content(input)).andExpect(status().isUnauthorized());
  mvc.perform(post("/auth/users").header("Authorization","Bearer "+admin).contentType(MediaType.APPLICATION_JSON).content(input)).andExpect(status().isCreated()).andExpect(jsonPath("$.passwordHash").doesNotExist());
  String employee=login("employee@example.test","EmployeeTest1234");
  assertEquals("EMPLOYEE",decoder.decode(employee).getClaimAsMap("app_metadata").get("role"));
  mvc.perform(get("/auth/users").header("Authorization","Bearer "+employee)).andExpect(status().isForbidden());
  mvc.perform(get("/auth/users").header("Authorization","Bearer "+admin)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
  String tampered=employee.substring(0,employee.lastIndexOf('.')+1)+"AAAAAAAA";
  mvc.perform(get("/auth/users").header("Authorization","Bearer "+tampered)).andExpect(status().isUnauthorized());
 }
}
