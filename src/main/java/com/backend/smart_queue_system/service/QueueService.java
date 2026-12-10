package com.backend.smart_queue_system.service;

import com.backend.smart_queue_system.dao.entity.Customer;
import com.backend.smart_queue_system.dao.repository.QueueRepository;
import com.backend.smart_queue_system.exception.InvalidStatusUpdateException;
import com.backend.smart_queue_system.exception.MaxCountExceededException;
import com.backend.smart_queue_system.exception.ResourceNotFoundException;
import com.backend.smart_queue_system.model.dto.AddCustomerRequestDto;
import com.backend.smart_queue_system.model.dto.CustomerResponseDto;
import com.backend.smart_queue_system.model.enums.CustomerStatus;
import com.backend.smart_queue_system.model.mapper.CustomerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class QueueService {
    @Value("${max_waiting_customer_count}")
    private int MAX_CUSTOMER_COUNT;
    private final CustomerMapper customerMapper;
    private final QueueRepository queueRepository;

    @Transactional
    public CustomerResponseDto addCustomer(AddCustomerRequestDto requestDto) {
        queueRepository.acquireQueueLock();

        int waitingCount = queueRepository.countByStatus(CustomerStatus.WAITING);
        if (waitingCount >= MAX_CUSTOMER_COUNT) {
            throw new MaxCountExceededException("Queue is full");
        }
        Customer customer = new Customer(requestDto.name().trim());
        queueRepository.saveAndFlush(customer);
        return customerMapper.toDto(customer, waitingCount + 1);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponseDto> getAllCustomers() {
        List<Customer> customers = queueRepository.findAllByOrderByCreatedAtAsc();
        List<CustomerResponseDto> result = new ArrayList<>();
        int position = 0;
        for (Customer customer : customers) {
            Integer number = customer.getStatus() == CustomerStatus.WAITING ? ++position : null;
            result.add(customerMapper.toDto(customer, number));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<CustomerResponseDto> getQueue() {
        List<Customer> waiting = queueRepository.findByStatusOrderByCreatedAtAsc(CustomerStatus.WAITING);
        return IntStream.range(0, waiting.size())
                .mapToObj(i -> customerMapper.toDto(waiting.get(i), i + 1))
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponseDto getCustomer(UUID id) {
        Customer customer =  queueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        return customerMapper.toDto(customer, getPositionOfCustomer(customer));
    }

    @Transactional
    public CustomerResponseDto getNextCustomer() {
        queueRepository.acquireQueueLock();

        Customer customer = queueRepository.findFirstByStatusOrderByCreatedAtAsc(CustomerStatus.WAITING)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        customer.setStatus(CustomerStatus.SERVING);
        queueRepository.save(customer);
        return customerMapper.toDto(customer);
    }

    @Transactional
    public void removeCustomer(UUID id) {
        queueRepository.acquireQueueLock();

        Customer customer = queueRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        if (customer.getStatus() != CustomerStatus.WAITING) {
            throw new InvalidStatusUpdateException("Only waiting customers can be removed from the queue");
        }
        queueRepository.delete(customer);
    }

    @Transactional
    public void markAsCompleted(UUID id) {
        Customer customer = queueRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        if (customer.getStatus().equals(CustomerStatus.SERVING)) {
            customer.setStatus(CustomerStatus.COMPLETED);
            queueRepository.save(customer);
            return;
        }
        throw new InvalidStatusUpdateException("Customer must be in serving list before being completed");
    }

    private Integer getPositionOfCustomer(Customer customer) {
        if (customer.getStatus() != CustomerStatus.WAITING) {
            return null;
        }
        List<Customer> customers = queueRepository.findByStatusOrderByCreatedAtAsc(CustomerStatus.WAITING);
        for (int number = 0; number < customers.size(); number++) {
            if (customer.getId().equals(customers.get(number).getId())) {
                return number + 1;
            }
        }
        return null;
    }


}
