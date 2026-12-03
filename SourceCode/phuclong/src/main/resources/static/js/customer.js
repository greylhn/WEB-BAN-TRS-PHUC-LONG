document.addEventListener("DOMContentLoaded", function () {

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
    document.querySelectorAll(".menu-product-image img")
        .forEach(function (img) {

            function showFallback() {

                const placeholder = document.createElement("div");
                placeholder.className = "menu-placeholder";

                const name = document.createElement("span");
                name.textContent = "PHÚC LONG";

                const subtitle = document.createElement("small");
                subtitle.textContent = "COFFEE & TEA";

                placeholder.append(name, subtitle);

                img.replaceWith(placeholder);
            }

            img.addEventListener("error", showFallback, {
                once: true
            });

            if (img.complete && img.naturalWidth === 0) {
                showFallback();
            }

        });

    // Khởi tạo
    filterProducts();

});
/* =========================
   SHOPPING CART
========================= */

document.addEventListener("DOMContentLoaded", function () {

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

});