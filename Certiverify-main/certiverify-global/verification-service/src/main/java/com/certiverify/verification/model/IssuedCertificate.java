package com.certiverify.verification.model;
import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="certificates")
public class IssuedCertificate{
 @Id private Long certificateId;private Long applicationId;private Long userId;private String courseName;private Instant issueDate;@Column(length=128)private String signature;
 public Long getCertificateId(){return certificateId;}public Long getApplicationId(){return applicationId;}public Long getUserId(){return userId;}public String getCourseName(){return courseName;}public Instant getIssueDate(){return issueDate;}public String getSignature(){return signature;}
}
