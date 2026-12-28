package com.wtn.gateway;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.security.interfaces.RSAPrivateKey;
import java.util.*;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={"PAYROLL_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:4200","eureka.client.enabled=false","logging.level.org.springframework.web.cors.reactive=DEBUG","spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8084"})
@AutoConfigureWebTestClient
class GatewayApiTest {
 static final RSAKey key=key();
 static final HttpServer server=start();
 static RSAKey key(){
  try{var generator=KeyPairGenerator.getInstance("RSA");generator.initialize(2048);var pair=generator.generateKeyPair();return new RSAKey.Builder((RSAPublicKey)pair.getPublic()).privateKey((RSAPrivateKey)pair.getPrivate()).keyID("test").build();}
  catch(Exception e){throw new IllegalStateException(e);}
 }
 static HttpServer start(){
  try{
   HttpServer s=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
   s.createContext("/employees",x->{
    byte[] payload=(x.getRequestURI().getPath()+"|"+x.getRequestHeaders().getFirst("Authorization")).getBytes(StandardCharsets.UTF_8);
    x.sendResponseHeaders(200,payload.length);try(var out=x.getResponseBody()){out.write(payload);}
   });
   s.createContext("/auth/jwks",x->{byte[] payload=new com.nimbusds.jose.jwk.JWKSet(key.toPublicJWK()).toString().getBytes(StandardCharsets.UTF_8);x.getResponseHeaders().add("Content-Type","application/json");x.sendResponseHeaders(200,payload.length);try(var out=x.getResponseBody()){out.write(payload);}});
   s.createContext("/auth/login",x->{byte[] payload="login reached".getBytes(StandardCharsets.UTF_8);x.sendResponseHeaders(200,payload.length);try(var out=x.getResponseBody()){out.write(payload);}});
   s.start();return s;
  }catch(Exception e){throw new IllegalStateException(e);}
 }
 @DynamicPropertySource static void services(DynamicPropertyRegistry p){
  p.add("spring.cloud.discovery.client.simple.instances.employee-service[0].uri",()->"http://127.0.0.1:"+server.getAddress().getPort());
  p.add("spring.cloud.discovery.client.simple.instances.auth-service[0].uri",()->"http://127.0.0.1:"+server.getAddress().getPort());
  p.add("spring.security.oauth2.resourceserver.jwt.jwk-set-uri",()->"http://127.0.0.1:"+server.getAddress().getPort()+"/auth/jwks");
 }
 @AfterAll static void stop(){server.stop(0);}
 @Autowired WebTestClient client;
 String token(String audience)throws Exception{
  var jwt=new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.RS256).keyID("test").build(),new JWTClaimsSet.Builder().issuer("http://localhost:8084").subject("demo").audience(audience).issueTime(Date.from(Instant.now().minusSeconds(10))).expirationTime(Date.from(Instant.now().plusSeconds(60))).build());
  jwt.sign(new RSASSASigner(key));return jwt.serialize();
 }
 @Test void gatewayRoutesAndCors()throws Exception{
  String valid=token("payroll");
  client.get().uri("/api/employees").exchange().expectStatus().isUnauthorized();
  client.options().uri("/api/employees").header("Origin","http://localhost:5173").header("Access-Control-Request-Method","GET").header("Access-Control-Request-Headers","authorization").exchange().expectStatus().isOk().expectHeader().valueEquals("Access-Control-Allow-Origin","http://localhost:5173");
  client.options().uri("/api/employees").header("Origin","https://untrusted.example.test").header("Access-Control-Request-Method","GET").exchange().expectStatus().isForbidden();
  client.post().uri("/api/auth/login").exchange().expectStatus().isOk().expectBody(String.class).isEqualTo("login reached");
  client.get().uri("/api/employees").header("Authorization","Bearer "+token("wrong")).exchange().expectStatus().isUnauthorized();
  client.get().uri("/api/employees").header("Authorization","Bearer "+valid).exchange().expectStatus().isOk().expectBody(String.class).isEqualTo("/employees|Bearer "+valid);
 }
}
