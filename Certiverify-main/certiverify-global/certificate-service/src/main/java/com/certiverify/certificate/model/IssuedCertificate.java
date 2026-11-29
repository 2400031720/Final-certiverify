package com.certiverify.certificate.model;
import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="certificates")
public class IssuedCertificate {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long certificateId;
 @Column(nullable=false) private Long applicationId; @Column(nullable=false) private Long userId;
 @Column(nullable=false) private String courseName; @Column(nullable=false) private Instant issueDate;
 @Column(nullable=false,length=128) private String signature;
 public IssuedCertificate(){}
 public Long getCertificateId(){return certificateId;}public void setCertificateId(Long v){certificateId=v;}
 public Long getApplicationId(){return applicationId;}public void setApplicationId(Long v){applicationId=v;}
 public Long getUserId(){return userId;}public void setUserId(Long v){userId=v;}
 public String getCourseName(){return courseName;}public void setCourseName(String v){courseName=v;}
 public Instant getIssueDate(){return issueDate;}public void setIssueDate(Instant v){issueDate=v;}
 public String getSignature(){return signature;}public void setSignature(String v){signature=v;}
}
