package com.example.dogs.mapper;

import com.example.dogs.domain.Dog;
import com.example.dogs.dto.DogResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "jsr330", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DogMapper {

    @Mapping(target = "supplier", expression = "java(dog.getSupplier() != null ? dog.getSupplier().getName() : null)")
    @Mapping(target = "statusCode", expression = "java(dog.getStatus() != null ? dog.getStatus().getCode() : null)")
    @Mapping(target = "leavingReasonCode", expression = "java(dog.getLeavingReason() != null ? dog.getLeavingReason().getCode() : null)")
    DogResponse toResponse(Dog dog);
}
