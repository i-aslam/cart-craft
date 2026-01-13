package dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDto {
    private Long productId;
    private String title;
    private String brand;
    private BigDecimal unitPrice;
    private Integer stock;
    private String details;

    private Long categoryId;
    private String categoryName;

    private List<ImageDto> images;
}
