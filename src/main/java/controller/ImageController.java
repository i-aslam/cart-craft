package controller;

import dto.ImageDto;
import exceptions.ResourceNotFoundException;
import model.Image;
import response.ApiResponse;
import service.image.IImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.sql.SQLException;
import java.util.List;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RequiredArgsConstructor
@RestController
@RequestMapping("${api.prefix}/images")
public class ImageController {

    private final IImageService images;

    // POST /api/v1/images?productId=123
    @PostMapping
    public ResponseEntity<ApiResponse> uploadForProduct(
            @RequestParam Long productId,
            @RequestPart("files") List<MultipartFile> files
    ) {
        try {
            List<ImageDto> saved = images.saveImages(productId, files);
            return ResponseEntity.ok(new ApiResponse("Images uploaded", saved));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Upload failed", e.getMessage()));
        }
    }

    // GET /api/v1/images/{imageId}/download
    @GetMapping("/{imageId}/download")
    public ResponseEntity<Resource> download(@PathVariable Long imageId) throws SQLException {
        Image found = images.getImageById(imageId);

        ByteArrayResource fileBytes = new ByteArrayResource(
                found.getImage().getBytes(1, (int) found.getImage().length())
        );

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(found.getFileType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + found.getFileName() + "\"")
                .body(fileBytes);
    }

    // PATCH /api/v1/images/{imageId}
    @PatchMapping("/{imageId}")
    public ResponseEntity<ApiResponse> replaceImage(
            @PathVariable Long imageId,
            @RequestPart("file") MultipartFile file
    ) {
        try {
            // If not found, service should throw ResourceNotFoundException
            images.updateImage(file, imageId);
            return ResponseEntity.ok(new ApiResponse("Image updated", null));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Update failed", e.getMessage()));
        }
    }

    // DELETE /api/v1/images/{imageId}
    @DeleteMapping("/{imageId}")
    public ResponseEntity<ApiResponse> removeImage(@PathVariable Long imageId) {
        try {
            images.deleteImageById(imageId);
            return ResponseEntity.ok(new ApiResponse("Image deleted", null));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Delete failed", e.getMessage()));
        }
    }
}
