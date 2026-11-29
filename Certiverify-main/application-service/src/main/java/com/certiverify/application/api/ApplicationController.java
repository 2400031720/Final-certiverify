package com.certiverify.application.api;
import com.certiverify.application.model.CertificateApplication;
import com.certiverify.application.repo.ApplicationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController @RequestMapping("/api/applications")
public class ApplicationController {
 private final ApplicationRepository repo;
 public ApplicationController(ApplicationRepository repo){this.repo=repo;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED)
 public CertificateApplication create(@RequestBody CertificateApplication a){
  a.setApplicationId(null); if(a.getUserId()==null||a.getCourseName()==null||a.getCourseName().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"userId and courseName are required");
  if(a.getStatus()==null||a.getStatus().isBlank())a.setStatus("PENDING");
  return repo.save(a);
 }
 @GetMapping public List<CertificateApplication> all(){return repo.findAll();}
 @GetMapping("/{id}") public CertificateApplication one(@PathVariable Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Application not found"));}
 @PutMapping("/{id}") public CertificateApplication update(@PathVariable Long id,@RequestBody CertificateApplication in){
  CertificateApplication a=one(id); if(in.getUserId()!=null)a.setUserId(in.getUserId());if(in.getCourseName()!=null&&!in.getCourseName().isBlank())a.setCourseName(in.getCourseName());if(in.getStatus()!=null&&!in.getStatus().isBlank())a.setStatus(in.getStatus());return repo.save(a);
 }
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){if(!repo.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Application not found");repo.deleteById(id);}
}
