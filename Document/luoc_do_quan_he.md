# Lược đồ quan hệ cơ sở dữ liệu PHUCLONG

Lược đồ được tổng hợp từ các entity của ứng dụng và tương ứng với cấu trúc trong [`Database/phuclong_schema.sql`](../Database/phuclong_schema.sql).

```mermaid
erDiagram
    ROLES ||--o{ USERS : "phân quyền"
    USERS ||--o| EMPLOYEES : "hồ sơ nhân viên"
    USERS ||--o{ ORDERS : "đặt"
    CATEGORIES ||--o{ PRODUCTS : "gồm"
    ORDERS ||--|{ ORDER_DETAILS : "có chi tiết"
    PRODUCTS ||--o{ ORDER_DETAILS : "được đặt"
    ORDERS ||--o{ PAYMENTS : "được thanh toán"

    ROLES {
        int role_id PK
        nvarchar role_name UK
        nvarchar description
    }

    USERS {
        int user_id PK
        int role_id FK
        nvarchar username UK
        nvarchar password
        nvarchar full_name
        nvarchar email UK
        nvarchar phone
        bit is_active
        datetime2 created_at
    }

    EMPLOYEES {
        int employee_id PK
        int user_id FK_UK
        nvarchar employee_code UK
        nvarchar position
        date hire_date
        decimal salary
        bit is_working
    }

    CATEGORIES {
        int category_id PK
        nvarchar category_name UK
        nvarchar description
        bit is_active
        datetime2 created_at
    }

    PRODUCTS {
        int product_id PK
        int category_id FK
        nvarchar product_name
        nvarchar description
        decimal price
        nvarchar image_url
        bit is_available
        datetime2 created_at
    }

    ORDERS {
        int order_id PK
        int user_id FK
        datetime2 order_date
        decimal total_amount
        nvarchar order_type
        nvarchar order_status
        nvarchar delivery_address
        nvarchar note
        datetime2 created_at
    }

    ORDER_DETAILS {
        int order_detail_id PK
        int order_id FK
        int product_id FK
        int quantity
        decimal unit_price
        decimal subtotal
        nvarchar size
        int sugar_level
        int ice_level
    }

    PAYMENTS {
        int payment_id PK
        int order_id FK
        nvarchar payment_method
        decimal payment_amount
        nvarchar payment_status
        nvarchar transaction_code
        datetime2 paid_at
        datetime2 created_at
    }
```

## Mô tả quan hệ

- `USERS.role_id` tham chiếu `ROLES.role_id`: một vai trò có thể gán cho nhiều tài khoản.
- `EMPLOYEES.user_id` tham chiếu duy nhất `USERS.user_id`: mỗi hồ sơ nhân viên gắn với một tài khoản.
- `ORDERS.user_id` tham chiếu `USERS.user_id`: một tài khoản có thể tạo nhiều đơn hàng.
- `PRODUCTS.category_id` tham chiếu `CATEGORIES.category_id`: một danh mục có thể có nhiều sản phẩm.
- `ORDER_DETAILS.order_id` tham chiếu `ORDERS.order_id`; `ORDER_DETAILS.product_id` tham chiếu `PRODUCTS.product_id`.
- `PAYMENTS.order_id` tham chiếu `ORDERS.order_id`: một đơn hàng có thể có nhiều bản ghi thanh toán.

`PK` là khóa chính, `FK` là khóa ngoại, `UK` là giá trị duy nhất. `FK_UK` vừa là khóa ngoại vừa có ràng buộc duy nhất.
