package com.certiverify.application.model;
import jakarta.persistence.*;
@Entity
@Table(name="applications")
public class CertificateApplication {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long applicationId;
 @Column(nullable=false) private Long userId;
 @Column(nullable=false) private String courseName;
 @Column(nullable=false) private String status="PENDING";
 public CertificateApplication(){}
 public Long getApplicationId(){return applicationId;} public void setApplicationId(Long v){applicationId=v;}
 public Long getUserId(){return userId;} public void setUserId(Long v){userId=v;}
 public String getCourseName(){return courseName;} public void setCourseName(String v){courseName=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
