// ==============================
// LẤY DANH SÁCH SẢN PHẨM TỪ API
// ==============================

async function fetchProducts() {

    const response = await fetch("/api/products", {
        method: "GET",
        headers: {
            "Accept": "application/json"
        }
    });

    // Kiểm tra phản hồi từ server
    if (!response.ok || response.redirected) {
        throw new Error(
            "Không thể tải danh sách sản phẩm."
        );
    }

    // Chuyển dữ liệu JSON thành mảng JavaScript
    const products = await response.json();

    // Kiểm tra định dạng dữ liệu
    if (!Array.isArray(products)) {
        throw new Error(
            "Dữ liệu sản phẩm không hợp lệ."
        );
    }

    return products;
}
// ==============================
// TẠO THẺ SẢN PHẨM
// ==============================

function createProductCard(product) {

    // Tạo khung sản phẩm
    const card = document.createElement("article");

    card.className = "menu-product-card";

    // Lưu thông tin phục vụ giỏ hàng và tìm kiếm
    card.dataset.id = product.productId;
    card.dataset.name = product.productName;
    card.dataset.category = product.categoryId;
    card.dataset.price = product.price;

    // Tạo cấu trúc giao diện
    card.innerHTML = `

        <div class="menu-product-image">
            <img loading="lazy">
        </div>

        <div class="menu-product-info">

            <span class="menu-product-category"></span>

            <h3></h3>

            <p class="menu-product-description"></p>

            <div class="menu-product-bottom">

                <span class="menu-product-price"></span>

                <button type="button"
                        class="add-to-cart-button">
                    <span>+</span> Thêm vào giỏ
                </button>

            </div>

        </div>

    `;

    // Hiển thị hình ảnh
    const image = card.querySelector("img");

    image.alt = product.productName;

    // Xử lý khi đường dẫn ảnh bị lỗi
    image.addEventListener("error", function () {

        image.src = "/images/logo.jpg";

    }, { once: true });

    // Sử dụng ảnh mặc định nếu không có ảnh
    image.src = product.imageUrl?.trim()
        || "/images/logo.jpg";

    // Hiển thị tên danh mục
    card.querySelector(
        ".menu-product-category"
    ).textContent = product.categoryName;

    // Hiển thị tên sản phẩm
    card.querySelector(
        "h3"
    ).textContent = product.productName;

    // Hiển thị mô tả
    card.querySelector(
        ".menu-product-description"
    ).textContent = product.description || "";

    // Hiển thị giá tiền
    card.querySelector(
        ".menu-product-price"
    ).textContent =
        Number(product.price).toLocaleString("vi-VN") + " đ";

    return card;
}
// ==============================
// HIỂN THỊ DANH SÁCH SẢN PHẨM
// ==============================

function renderProducts(products) {

    const grids = document.querySelectorAll(
        ".menu-product-grid"
    );

    // Xóa dữ liệu cũ
    grids.forEach(function (grid) {
        grid.replaceChildren();
    });

    // Duyệt danh sách sản phẩm
    products.forEach(function (product) {

        const grid = document.querySelector(
            `.menu-product-grid[data-category="${product.categoryId}"]`
        );

        if (!grid) {
            return;
        }

        const card = createProductCard(product);

        grid.appendChild(card);

    });

}
function initMenu() {

    const categoryButtons = document.querySelectorAll(
        ".category-button"
    );

    const categorySections = document.querySelectorAll(
        ".category-section-menu"
    );

    const searchInput = document.getElementById("searchInput");

    const productCount = document.getElementById("productCount");

    const emptyProducts = document.getElementById("emptyProducts");

    if (!searchInput || !productCount || !emptyProducts) {
        return;
    }

    let selectedCategory = "all";

    // Chuẩn hóa tiếng Việt để tìm kiếm không dấu
    function normalizeText(text) {

        return String(text || "")
            .toLowerCase()
            .normalize("NFD")
            .replace(/[\u0300-\u036f]/g, "")
            .replace(/đ/g, "d")
            .trim();
    }

    // Lọc sản phẩm
    function filterProducts() {

        const keyword = normalizeText(searchInput.value);

        let totalVisible = 0;

        categorySections.forEach(function (section) {

            const categoryId = section.dataset.category;

            const products = section.querySelectorAll(
                ".menu-product-card"
            );

            let visibleInCategory = 0;

            const matchCategory =
                selectedCategory === "all" ||
                selectedCategory === categoryId;

            products.forEach(function (product) {

                const productName = normalizeText(
                    product.dataset.name
                );

                const matchSearch =
                    productName.includes(keyword);

                const visible =
                    matchCategory && matchSearch;

                product.hidden = !visible;

                if (visible) {
                    visibleInCategory++;
                    totalVisible++;
                }

            });

            // Ẩn cả danh mục nếu không còn sản phẩm phù hợp
            section.hidden =
                !matchCategory || visibleInCategory === 0;

        });

        // Cập nhật tổng số sản phẩm
        productCount.textContent =
            totalVisible + " sản phẩm";

        // Thông báo khi không có kết quả
        emptyProducts.hidden = totalVisible !== 0;

    }

    // Sự kiện chọn danh mục
    categoryButtons.forEach(function (button) {

        button.addEventListener("click", function () {

            categoryButtons.forEach(function (item) {
                item.classList.remove("active");
            });

            button.classList.add("active");

            selectedCategory = button.dataset.category;

            filterProducts();

        });

    });

    // Sự kiện tìm kiếm
    searchInput.addEventListener("input", filterProducts);

    // Hiển thị dự phòng nếu ảnh bị lỗi
    
    // Khởi tạo
        filterProducts();

}
/* =========================
   SHOPPING CART
========================= */

function initCart() {
    const CART_KEY = "phuclong_cart";

    const cartCount = document.getElementById("cartCount");

    const addButtons = document.querySelectorAll(
        ".add-to-cart-button"
    );

    let toastTimer;

    // Lấy giỏ hàng từ LocalStorage
    function getCart() {
        try {
            const data = JSON.parse(
                localStorage.getItem(CART_KEY) || "[]"
            );

            return Array.isArray(data) ? data : [];
        } catch (error) {
            return [];
        }
    }

    // Lưu giỏ hàng
    function saveCart(cart) {
        localStorage.setItem(
            CART_KEY,
            JSON.stringify(cart)
        );
    }

    // Cập nhật số lượng trên header
    function updateCartCount() {

        const cart = getCart();

        const totalQuantity = cart.reduce(
            function (total, item) {
                return total + Number(item.quantity);
            },
            0
        );

        if (cartCount) {
            cartCount.textContent = totalQuantity;
        }
    }

    // Hiển thị thông báo
    function showToast(message) {

        let toast = document.querySelector(".cart-toast");

        if (!toast) {
            toast = document.createElement("div");

            toast.className = "cart-toast";
            toast.setAttribute("role", "status");

            document.body.appendChild(toast);
        }

        toast.textContent = message;
        toast.classList.add("show");

        clearTimeout(toastTimer);

        toastTimer = setTimeout(function () {
            toast.classList.remove("show");
        }, 2500);
    }

    // Thêm sản phẩm vào giỏ
    function addToCart(product) {

        const cart = getCart();

        const existingProduct = cart.find(
            function (item) {
                return Number(item.productId) === product.productId;
            }
        );

        // Nếu sản phẩm đã tồn tại thì tăng số lượng
        if (existingProduct) {

            existingProduct.quantity =
                Number(existingProduct.quantity) + 1;

        } else {

            cart.push({
                productId: product.productId,
                productName: product.productName,
                price: product.price,
                imageUrl: product.imageUrl,
                quantity: 1
            });
        }

        try {
            saveCart(cart);
        } catch (error) {
            showToast("Không thể lưu giỏ hàng.");
            return false;
        }

        updateCartCount();

        showToast(
            "Đã thêm " + product.productName + " vào giỏ hàng!"
        );

        return true;
    }

    // Xử lý sự kiện nhấn nút
    addButtons.forEach(function (button) {

        button.addEventListener("click", function () {

            const card = button.closest(
                ".menu-product-card"
            );

            if (!card) {
                return;
            }

            const image = card.querySelector(
                ".menu-product-image img"
            );

            const product = {
                productId: Number(card.dataset.id),
                productName: card.dataset.name,
                price: Number(card.dataset.price),
                imageUrl: image ? image.getAttribute("src") : ""
            };

            if (
                !Number.isInteger(product.productId) ||
                product.productId <= 0 ||
                !product.productName ||
                !Number.isFinite(product.price) ||
                product.price < 0
            ) {
                showToast("Thông tin sản phẩm không hợp lệ.");
                return;
            }

            if (addToCart(product)) {

                button.textContent = "✓ Đã thêm";
                button.classList.add("added");
                button.disabled = true;

                setTimeout(function () {

                    button.textContent = "+ Thêm vào giỏ";
                    button.classList.remove("added");
                    button.disabled = false;

                }, 800);
            }

        });

    });

    // Cập nhật số lượng khi tải lại trang
    updateCartCount();

    // Đồng bộ khi thay đổi giỏ hàng ở tab khác
    window.addEventListener("storage", function (event) {
        if (event.key === CART_KEY) {
            updateCartCount();
        }
    });

}
// ==============================
// KHỞI TẠO TRANG THỰC ĐƠN
// ==============================

document.addEventListener("DOMContentLoaded", async function () {

    const loading = document.getElementById(
        "loadingProducts"
    );

    const errorMessage = document.getElementById(
        "productError"
    );

    const emptyProducts = document.getElementById(
        "emptyProducts"
    );

    try {

        // Lấy sản phẩm từ API
        const products = await fetchProducts();

        // Hiển thị sản phẩm
        renderProducts(products);

        // Xử lý trường hợp không có sản phẩm
        if (products.length === 0) {

            emptyProducts.textContent =
                "Hiện tại chưa có sản phẩm nào.";

        }

        // Khởi tạo tìm kiếm và lọc danh mục
        initMenu();

        // Khởi tạo chức năng giỏ hàng
        initCart();

    } catch (error) {

        console.error("Lỗi tải thực đơn:", error);

        errorMessage.hidden = false;

        emptyProducts.hidden = true;

        document.querySelectorAll(
            ".category-section-menu"
        ).forEach(function (section) {

            section.hidden = true;

        });

    } finally {

        // Ẩn thông báo đang tải
        loading.hidden = true;

    }

});