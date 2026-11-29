package com.certiverify.certificate.security;
import jakarta.servlet.*;import jakarta.servlet.http.*;import org.springframework.beans.factory.annotation.Value;import org.springframework.http.HttpHeaders;import org.springframework.stereotype.Component;import org.springframework.web.filter.OncePerRequestFilter;
import javax.crypto.Mac;import javax.crypto.spec.SecretKeySpec;import java.io.*;import java.nio.charset.StandardCharsets;import java.security.MessageDigest;import java.util.Base64;
@Component public class JwtFilter extends OncePerRequestFilter{
 @Value("${security.jwt.secret}")private String secret;
 protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
 String auth=req.getHeader(HttpHeaders.AUTHORIZATION);if(auth==null||!auth.startsWith("Bearer ")||!valid(auth.substring(7))){res.setStatus(401);res.getWriter().write("Missing or invalid bearer token");return;}chain.doFilter(req,res);}
 private boolean valid(String token){try{String[] p=token.split("\\.");if(p.length!=3)return false;Mac m=Mac.getInstance("HmacSHA256");m.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));if(!MessageDigest.isEqual(m.doFinal((p[0]+"."+p[1]).getBytes(StandardCharsets.UTF_8)),Base64.getUrlDecoder().decode(p[2])))return false;String payload=new String(Base64.getUrlDecoder().decode(p[1]),StandardCharsets.UTF_8);java.util.regex.Matcher x=java.util.regex.Pattern.compile("\"exp\"\\s*:\\s*(\\d+)").matcher(payload);return x.find()&&Long.parseLong(x.group(1))>java.time.Instant.now().getEpochSecond();}catch(Exception e){return false;}}
}
