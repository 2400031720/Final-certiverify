
package com.certiverify.certificate.api;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.certiverify.certificate.model.IssuedCertificate;
import com.certiverify.certificate.service.IssuedCertificateService;

@RestController
@RequestMapping("/certificates")
public class IssuedCertificateController {

    private final IssuedCertificateService service;

    public IssuedCertificateController(IssuedCertificateService service) {
        this.service = service;
    }

    // CREATE
    @PostMapping
    public IssuedCertificate create(
            @RequestBody IssuedCertificate certificate) {
        return service.create(certificate);
    }

    // READ ALL
    @GetMapping
    public List<IssuedCertificate> getAll() {
        return service.getAll();
    }

    // READ BY ID
    @GetMapping("/{id}")
    public IssuedCertificate getById(@PathVariable("id") Long id) {
        return service.getById(id);
    }
    

    // UPDATE
    @PutMapping("/{id}")
    public IssuedCertificate update(
            @PathVariable("id") Long id,
            @RequestBody IssuedCertificate certificate) {
        return service.update(id, certificate);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public String delete(@PathVariable("id") Long id) {
        service.delete(id);
        return "Certificate deleted successfully";
    }
}
