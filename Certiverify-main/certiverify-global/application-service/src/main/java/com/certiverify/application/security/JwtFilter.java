package com.certiverify.application.security;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
@Component
public class JwtFilter extends OncePerRequestFilter {
 @Value("${security.jwt.secret}") private String secret;
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException {
  String path=req.getRequestURI();
  if(path.startsWith("/actuator") || "OPTIONS".equals(req.getMethod())){chain.doFilter(req,res);return;}
  String auth=req.getHeader(HttpHeaders.AUTHORIZATION);
  if(auth==null||!auth.startsWith("Bearer ")||!valid(auth.substring(7))){res.setStatus(401);res.setContentType("application/json");res.getWriter().write("{\"error\":\"Missing or invalid bearer token\"}");return;}
  chain.doFilter(req,res);
 }
 private boolean valid(String token){try{
  String[] p=token.split("\\."); if(p.length!=3)return false;
  String input=p[0]+"."+p[1]; Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));
  byte[] expected=mac.doFinal(input.getBytes(StandardCharsets.UTF_8));byte[] actual=Base64.getUrlDecoder().decode(p[2]);
  if(!MessageDigest.isEqual(expected,actual))return false;
  String payload=new String(Base64.getUrlDecoder().decode(p[1]),StandardCharsets.UTF_8);
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("\"exp\"\\s*:\\s*(\\d+)").matcher(payload);
  return m.find() && Long.parseLong(m.group(1))>java.time.Instant.now().getEpochSecond();
 }catch(Exception e){return false;}}
}
