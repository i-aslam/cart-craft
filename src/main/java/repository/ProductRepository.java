package repository;

import model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // category.label instead of category.name
    List<Product> findByCategory_Label(String categoryLabel);

    List<Product> findByBrand(String brand);

    List<Product> findByCategory_LabelAndBrand(String categoryLabel, String brand);

    // title instead of name
    List<Product> findByTitle(String title);

    List<Product> findByBrandAndTitle(String brand, String title);

    Long countByBrandAndTitle(String brand, String title);
}
