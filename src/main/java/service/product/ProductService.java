package service.product;

import dto.ImageDto;
import dto.ProductDto;
import exceptions.ResourceNotFoundException;
import model.Category;
import model.Image;
import model.Product;
import repository.CategoryRepository;
import repository.ImageRepository;
import repository.ProductRepository;
import request.AddProductRequest;
import request.ProductUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService implements IProductService {

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final ImageRepository images;

    @Override
    public Product addProduct(AddProductRequest req) {
        Category category = categories.findById(req.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Product p = new Product();
        p.setTitle(req.getTitle());
        p.setBrand(req.getBrand());
        p.setUnitPrice(req.getUnitPrice());
        p.setStock(req.getStock());
        p.setDescription(req.getDescription());
        p.setCategory(category);

        return products.save(p);
    }

    @Override
    public Product getProductById(Long id) {
        return products.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }

    @Override
    public void deleteProductById(Long id) {
        products.findById(id).ifPresentOrElse(
                products::delete,
                () -> { throw new ResourceNotFoundException("Product not found"); }
        );
    }

    @Override
    public Product updateProduct(ProductUpdateRequest req, Long productId) {
        Product existing = getProductById(productId);

        if (req.getTitle() != null) existing.setTitle(req.getTitle());
        if (req.getBrand() != null) existing.setBrand(req.getBrand());
        if (req.getUnitPrice() != null) existing.setUnitPrice(req.getUnitPrice());
        if (req.getStock() != null) existing.setStock(req.getStock());
        if (req.getDescription() != null) existing.setDescription(req.getDescription());

        if (req.getCategoryId() != null) {
            Category category = categories.findById(req.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            existing.setCategory(category);
        }

        return products.save(existing);
    }

    @Override
    public List<Product> getAllProducts() {
        return products.findAll();
    }

    @Override
    public List<Product> getProductsByCategory(String categoryLabel) {
        return products.findByCategory_Label(categoryLabel);
    }

    @Override
    public List<Product> getProductsByBrand(String brand) {
        return products.findByBrand(brand);
    }

    @Override
    public List<Product> getProductsByCategoryAndBrand(String categoryLabel, String brand) {
        return products.findByCategory_LabelAndBrand(categoryLabel, brand);
    }

    @Override
    public List<Product> getProductsByName(String title) {
        return products.findByTitle(title);
    }

    @Override
    public List<Product> getProductsByBrandAndName(String brand, String title) {
        return products.findByBrandAndTitle(brand, title);
    }

    @Override
    public Long countProductsByBrandAndName(String brand, String title) {
        return products.countByBrandAndTitle(brand, title);
    }

    @Override
    public List<ProductDto> getConvertedProducts(List<Product> list) {
        return list.stream().map(this::convertToDto).toList();
    }

    @Override
    public ProductDto convertToDto(Product product) {
        List<Image> productImages = images.findByProduct_Id(product.getId());

        List<ImageDto> imgDtos = productImages.stream()
                .map(img -> ImageDto.builder()
                        .imageId(img.getId())
                        .name(img.getFileName())
                        .url(img.getDownloadUrl())
                        .build())
                .toList();

        return ProductDto.builder()
                .productId(product.getId())
                .title(product.getTitle())
                .brand(product.getBrand())
                .unitPrice(product.getUnitPrice())
                .stock(product.getStock())
                .description(product.getDescription())
                .category(product.getCategory() != null ? product.getCategory().getLabel() : null)
                .images(imgDtos)
                .build();
    }
}
