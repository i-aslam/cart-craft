package service.image;

import dto.ImageDto;
import exceptions.ResourceNotFoundException;
import model.Image;
import model.Product;
import repository.ImageRepository;
import service.product.IProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ImageService implements IImageService {

    private final ImageRepository images;
    private final IProductService products;

    @Override
    public Image getImageById(Long id) {
        return images.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Image not found: " + id));
    }

    @Override
    public void deleteImageById(Long id) {
        images.findById(id).ifPresentOrElse(
                images::delete,
                () -> { throw new ResourceNotFoundException("Image not found: " + id); }
        );
    }

    @Override
    public List<ImageDto> saveImages(Long productId, List<MultipartFile> files) {
        Product product = products.getProductById(productId);

        List<ImageDto> result = new ArrayList<>();
        for (MultipartFile file : files) {
            try {
                Image img = new Image();
                img.setFileName(file.getOriginalFilename());
                img.setFileType(file.getContentType());
                img.setImage(file.getBytes());
                img.setProduct(product);

                Image saved = images.save(img);

                String url = "/api/v1/images/" + saved.getId() + "/download";
                saved.setDownloadUrl(url);
                images.save(saved);

                result.add(ImageDto.builder()
                        .imageId(saved.getId())
                        .name(saved.getFileName())
                        .url(saved.getDownloadUrl())
                        .build());

            } catch (IOException e) {
                throw new RuntimeException("Failed to save image: " + e.getMessage());
            }
        }

        return result;
    }

    @Override
    public void updateImage(MultipartFile file, Long imageId) {
        Image img = getImageById(imageId);

        try {
            img.setFileName(file.getOriginalFilename());
            img.setFileType(file.getContentType());
            img.setImage(file.getBytes());
            images.save(img);
        } catch (IOException e) {
            throw new RuntimeException("Failed to update image: " + e.getMessage());
        }
    }
}
