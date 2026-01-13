package service.category;

import exceptions.AlreadyExistsException;
import exceptions.ResourceNotFoundException;
import model.Category;
import repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryService implements ICategoryService {

    private final CategoryRepository categories;

    @Override
    public Category getCategoryById(Long id) {
        return categories.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }

    @Override
    public Category getCategoryByName(String label) {
        Category found = categories.findByLabel(label);
        if (found == null) throw new ResourceNotFoundException("Category not found");
        return found;
    }

    @Override
    public List<Category> getAllCategories() {
        return categories.findAll();
    }

    @Override
    public Category addCategory(Category category) {
        String label = category.getLabel();

        return Optional.ofNullable(label)
                .map(String::trim)
                .filter(l -> !l.isEmpty())
                .map(l -> {
                    if (categories.existsByLabel(l)) {
                        throw new AlreadyExistsException("Category '" + l + "' already exists");
                    }
                    Category c = new Category();
                    c.setLabel(l);
                    return categories.save(c);
                })
                .orElseThrow(() -> new AlreadyExistsException("Category label is required"));
    }

    @Override
    public Category updateCategory(Category category, Long id) {
        Category existing = getCategoryById(id);

        String newLabel = category.getLabel();
        if (newLabel == null || newLabel.trim().isEmpty()) {
            throw new AlreadyExistsException("Category label is required");
        }

        existing.setLabel(newLabel.trim());
        return categories.save(existing);
    }

    @Override
    public void deleteCategoryById(Long id) {
        categories.findById(id).ifPresentOrElse(
                categories::delete,
                () -> { throw new ResourceNotFoundException("Category not found"); }
        );
    }
}
