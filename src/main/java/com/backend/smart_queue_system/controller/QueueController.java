package com.backend.smart_queue_system.controller;

import com.backend.smart_queue_system.model.dto.AddCustomerRequestDto;
import com.backend.smart_queue_system.model.dto.CustomerResponseDto;
import com.backend.smart_queue_system.service.QueueService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/queue")
@RequiredArgsConstructor
public class QueueController {
    private final QueueService queueService;

    @GetMapping
    public ResponseEntity<List<CustomerResponseDto>> getQueue() {
        return ResponseEntity.ok(queueService.getQueue());
    }

    @GetMapping("/all")
    public ResponseEntity<List<CustomerResponseDto>> getAllCustomers() {
        return ResponseEntity.ok(queueService.getAllCustomers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDto> getCustomerNumber(@PathVariable UUID id) {
        return ResponseEntity.ok(queueService.getCustomer(id));
    }

    @PostMapping
    public ResponseEntity<CustomerResponseDto> addCustomer(@Valid @RequestBody AddCustomerRequestDto requestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(queueService.addCustomer(requestDto));
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<Void> markAsCompleted(@PathVariable UUID id) {
        queueService.markAsCompleted(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PostMapping("/next")
    public ResponseEntity<CustomerResponseDto> nextCustomer() {
        return ResponseEntity.ok(queueService.getNextCustomer());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable UUID id) {
        queueService.removeCustomer(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
