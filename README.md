A Spring Boot RESTful shopping cart API with products, categories, carts, orders, and product image upload/download

Technologies Used:
- Java 17
- Spring Boot (Web, Data JPA, Validation)
- MySQL
- Hibernate (JPA)
- Maven
- Lombok
- ModelMapper

Features:
- Product CRUD + filters (by brand, category, title/name) + product count queries
- Category CRUD + duplicate-prevention checks
- Cart management (create/initialize cart, add/remove items, update quantities, compute totals, clear cart)
- Order placement from cart + order history retrieval + order status tracking
- Product image upload/download/update/delete endpoints (multipart support)
- DTO-based responses + consistent ApiResponse wrapper + custom exceptions
