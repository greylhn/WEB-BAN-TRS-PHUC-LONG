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