package br.edu.catolica.ppi.service;

import br.edu.catolica.ppi.domain.Product;
import br.edu.catolica.ppi.dto.ProductDTO;
import br.edu.catolica.ppi.exception.ProductAlreadyExistsException;
import br.edu.catolica.ppi.mapper.ProductMapper;
import br.edu.catolica.ppi.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
import static br.edu.catolica.ppi.constants.ProductConstants.*;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductDTO create(ProductDTO dto) {
        productRepository.findByDescriptionAndMaker(dto.getDescription(), dto.getMaker())
                .ifPresent(p -> { throw new ProductAlreadyExistsException(PRODUCT_ALREADY_EXISTS); });

        Product product = productMapper.dtoToEntity(dto);
        return productMapper.entityToDTO(productRepository.save(product));
    }

    public List<ProductDTO> findAll() {
        return productRepository.findAll().stream()
                .map(productMapper::entityToDTO)
                .collect(Collectors.toList());
    }

    public ProductDTO update(Long id, ProductDTO dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));


        productRepository.findByDescriptionAndMaker(dto.getDescription(), dto.getMaker())
                .ifPresent(p -> {
                    if(!p.getId().equals(id)) throw new ProductAlreadyExistsException(PRODUCT_ALREADY_EXISTS);
                });

        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setMaker(dto.getMaker());
        return productMapper.entityToDTO(productRepository.save(product));
    }

    public void delete(Long id) {
        productRepository.deleteById(id);
    }
}
