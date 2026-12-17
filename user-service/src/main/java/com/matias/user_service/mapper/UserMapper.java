package com.matias.user_service.mapper;

import com.matias.user_service.dto.UserRequestDTO;
import com.matias.user_service.dto.UserResponseDTO;
import com.matias.user_service.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    User toEntity(UserRequestDTO dto);

    UserResponseDTO toResponse(User user);

}