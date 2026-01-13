package service.product;

import dto.ProductDto;
import model.Product;
import request.AddProductRequest;
import request.ProductUpdateRequest;

import java.util.List;

public interface IProductService {
    Product addProduct(AddProductRequest product);
    Product getProductById(Long id);
    void deleteProductById(Long id);
    Product updateProduct(ProductUpdateRequest product, Long productId);

    List<Product> getAllProducts();
    List<Product> getProductsByCategory(String categoryLabel);
    List<Product> getProductsByBrand(String brand);
    List<Product> getProductsByCategoryAndBrand(String categoryLabel, String brand);
    List<Product> getProductsByName(String title);
    List<Product> getProductsByBrandAndName(String brand, String title);
    Long countProductsByBrandAndName(String brand, String title);

    List<ProductDto> getConvertedProducts(List<Product> products);
    ProductDto convertToDto(Product product);
}
