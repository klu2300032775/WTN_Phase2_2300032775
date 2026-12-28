package com.wtn.auth;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;

@Configuration
public class JwtKeys {
 @Bean RSAKey signingKey(@Value("${payroll.auth.private-key}") Resource privateKey,@Value("${payroll.auth.public-key}") Resource publicKey)throws Exception{
  try(var privateStream=privateKey.getInputStream();var publicStream=publicKey.getInputStream()){
   RSAPrivateKey priv=RsaKeyConverters.pkcs8().convert(privateStream);
   RSAPublicKey pub=RsaKeyConverters.x509().convert(publicStream);
   if(priv==null||pub==null||!priv.getModulus().equals(pub.getModulus())||pub.getModulus().bitLength()<2048)throw new IllegalStateException("Matching RSA keys of at least 2048 bits required");
   return new RSAKey.Builder(pub).privateKey(priv).keyID("payroll-local-v1").build();
  }
 }
 @Bean JwtEncoder encoder(RSAKey key){return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(key)));}
 @Bean JwtDecoder decoder(RSAKey key,@Value("${payroll.auth.issuer}")String issuer,@Value("${payroll.auth.audience}")String audience)throws Exception{
  NimbusJwtDecoder decoder=NimbusJwtDecoder.withPublicKey(key.toRSAPublicKey()).signatureAlgorithm(SignatureAlgorithm.RS256).build();
  OAuth2TokenValidator<Jwt> audienceValidator=token->token.getAudience().contains(audience)&&token.getSubject()!=null&&!token.getSubject().isBlank()?OAuth2TokenValidatorResult.success():OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token","Invalid audience or subject",null));
  decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer(issuer),audienceValidator));
  return decoder;
 }
}
