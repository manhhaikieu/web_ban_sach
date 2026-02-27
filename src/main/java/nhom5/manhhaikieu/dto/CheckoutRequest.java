package nhom5.manhhaikieu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class CheckoutRequest {
    @NotBlank(message = "Recipient name is required")
    private String recipientName;

    @NotBlank(message = "Shipping address is required")
    private String shippingAddress;

    @Length(min = 10, max = 10, message = "Phone must be exactly 10 digits")
    @Pattern(regexp = "^0\\d{9}$", message = "Phone must start with 0 and contain only numbers")
    private String phoneNumber;
}
