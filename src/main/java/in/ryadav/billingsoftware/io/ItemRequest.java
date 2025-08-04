package in.ryadav.billingsoftware.io;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ItemRequest {

    private String name;
    private BigDecimal price;
    private String categoryId;
    private String description;

}
