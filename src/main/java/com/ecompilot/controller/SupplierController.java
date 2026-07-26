package com.ecompilot.controller;

import com.ecompilot.entity.Supplier;
import com.ecompilot.repository.SupplierRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/suppliers")
@CrossOrigin(origins = "*")
public class SupplierController {

    private final SupplierRepository supplierRepository;

    public SupplierController(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    @GetMapping
    public ResponseEntity<?> listSuppliers() {
        return ResponseEntity.ok(Map.of("success", true, "data", supplierRepository.findAll()));
    }

    @PostMapping
    public ResponseEntity<?> createSupplier(@RequestBody Supplier supplier) {
        return ResponseEntity.ok(Map.of("success", true, "data", supplierRepository.save(supplier)));
    }
}
