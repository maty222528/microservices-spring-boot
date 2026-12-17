
package com.matias.productservice.mapper;

import org.mapstruct.Mapper;

import com.matias.productservice.dto.ProductRequestDTO;
import com.matias.productservice.dto.ProductResponseDTO;
import com.matias.productservice.entity.Product;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    Product toEntity(ProductRequestDTO dto);

    ProductResponseDTO toResponseDTO(Product product);
}
