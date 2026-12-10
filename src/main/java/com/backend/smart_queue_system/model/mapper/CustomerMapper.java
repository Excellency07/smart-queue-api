package com.backend.smart_queue_system.model.mapper;

import com.backend.smart_queue_system.dao.entity.Customer;
import com.backend.smart_queue_system.model.dto.CustomerResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    @Mapping(target = "position", ignore = true)
    CustomerResponseDto toDto(Customer customer);

    CustomerResponseDto toDto(Customer customer, Integer position);
}
