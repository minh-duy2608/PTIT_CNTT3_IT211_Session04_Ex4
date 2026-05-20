package btvn.it211_ss4_ex4;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    // Giả lập Database bằng List
    private List<Product> productList;

    public ProductController() {
        productList = new ArrayList<>();
        productList.add(new Product("P001", "Bàn phím cơ", 1500000));
        productList.add(new Product("P002", "Chuột không dây", 500000));
    }

    /**
     * Cập nhật thông tin sản phẩm (PUT)
     * URI: PUT /api/v1/products/{productId}
     */
    @PutMapping("/{productId}")
    public ResponseEntity<?> updateProduct(
            @PathVariable String productId,
            @RequestBody Product updatedProduct) {

        // 1. Tìm kiếm sản phẩm trong danh sách
        Optional<Product> existingProductOpt = productList.stream()
                .filter(p -> p.getProductId().equals(productId))
                .findFirst();

        // 2. Xử lý trường hợp không tìm thấy (Trả về 404 Not Found kèm thông báo lỗi)
        if (existingProductOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Lỗi: Không tìm thấy sản phẩm có ID = " + productId);
        }

        // 3. Cập nhật dữ liệu nếu tìm thấy
        Product existingProduct = existingProductOpt.get();
        existingProduct.setName(updatedProduct.getName());
        existingProduct.setPrice(updatedProduct.getPrice());

        // 4. Trả về sản phẩm sau khi cập nhật thành công (200 OK)
        return ResponseEntity.ok(existingProduct);
    }

    /**
     * Xóa sản phẩm (DELETE)
     * URI: DELETE /api/v1/products/{productId}
     */
    @DeleteMapping("/{productId}")
    public ResponseEntity<?> deleteProduct(@PathVariable String productId) {

        // 1. Tìm kiếm sản phẩm
        Optional<Product> existingProductOpt = productList.stream()
                .filter(p -> p.getProductId().equals(productId))
                .findFirst();

        // 2. Xử lý trường hợp không tìm thấy (Trả về 404 Not Found)
        if (existingProductOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Lỗi: Xóa thất bại. Không tìm thấy sản phẩm có ID = " + productId);
        }

        // 3. Xóa sản phẩm khỏi danh sách
        productList.remove(existingProductOpt.get());

        // 4. Trả về thông báo xác nhận thành công (200 OK, không trả body rỗng)
        return ResponseEntity.ok("Thành công: Đã xóa sản phẩm có ID = " + productId);
    }

    // --- Inner class Product (Đóng vai trò như Model/Entity) ---
    static class Product {
        private String productId;
        private String name;
        private double price;

        public Product() {}

        public Product(String productId, String name, double price) {
            this.productId = productId;
            this.name = name;
            this.price = price;
        }

        // Getters & Setters bắt buộc phải có cho Jackson
        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
    }
}
