document.addEventListener("DOMContentLoaded", function () {

    const CART_KEY = "phuclong_cart";

    const cartItems = document.getElementById("cartItems");
    const emptyCart = document.getElementById("emptyCart");
    const cartCount = document.getElementById("cartCount");
    const totalQuantity = document.getElementById("totalQuantity");
    const subtotal = document.getElementById("subtotal");
    const totalPrice = document.getElementById("totalPrice");
    const checkoutButton = document.getElementById("checkoutButton");
    const clearCartButton = document.getElementById("clearCartButton");
    const cartMessage = document.getElementById("cartMessage");

    // LẤY DỮ LIỆU GIỎ HÀNG

    function getCart() {
        try {
            const data = JSON.parse(
                localStorage.getItem(CART_KEY) || "[]"
            );

            if (!Array.isArray(data)) {
                return [];
            }

            return data.filter(item =>
                item &&
                Number.isInteger(Number(item.productId)) &&
                Number(item.productId) > 0 &&
                Number.isInteger(Number(item.quantity)) &&
                Number(item.quantity) > 0 &&
                Number.isFinite(Number(item.price)) &&
                Number(item.price) >= 0
            );

        } catch (error) {
            return [];
        }
    }

    // LƯU GIỎ HÀNG

    function saveCart(cart) {
        try {
            localStorage.setItem(
                CART_KEY,
                JSON.stringify(cart)
            );

            renderCart();

        } catch (error) {
            cartMessage.textContent =
                "Không thể lưu giỏ hàng. Vui lòng thử lại.";
        }
    }

    // ĐỊNH DẠNG TIỀN VIỆT NAM

    function formatMoney(amount) {
        return new Intl.NumberFormat("vi-VN")
            .format(amount) + " đ";
    }

    // TĂNG GIẢM SỐ LƯỢNG

    function changeQuantity(productId, change) {

        const cart = getCart();

        const item = cart.find(product =>
            Number(product.productId) === Number(productId)
        );

        if (!item) {
            return;
        }

        const newQuantity =
            Number(item.quantity) + change;

        if (newQuantity < 1) {
            return;
        }

        item.quantity = newQuantity;

        saveCart(cart);
    }

    // XÓA MỘT SẢN PHẨM

    function removeProduct(productId) {

        const cart = getCart().filter(item =>
            Number(item.productId) !== Number(productId)
        );

        saveCart(cart);
    }

    // TẠO PHẦN TỬ HTML

    function createElement(tag, className, text) {

        const element = document.createElement(tag);

        if (className) {
            element.className = className;
        }

        if (text !== undefined) {
            element.textContent = text;
        }

        return element;
    }

    // TẠO HÌNH ẢNH SẢN PHẨM

    function createProductImage(product) {

        const container = createElement(
            "div",
            "cart-item-image"
        );

        function showPlaceholder() {

            container.replaceChildren(
                createElement(
                    "span",
                    "cart-image-placeholder",
                    "PHÚC LONG"
                )
            );
        }

        if (product.imageUrl) {

            const img = document.createElement("img");

            img.alt = product.productName;

            img.addEventListener("error", showPlaceholder, {
                once: true
            });

            img.src = product.imageUrl;

            container.appendChild(img);

        } else {
            showPlaceholder();
        }

        return container;
    }

    // TẠO MỘT DÒNG SẢN PHẨM

    function createCartItem(product) {

        const row = createElement("article", "cart-item");

        // THÔNG TIN SẢN PHẨM

        const productInfo = createElement(
            "div",
            "cart-item-product"
        );

        const image = createProductImage(product);

        const details = createElement("div");

        const name = createElement(
            "h3",
            "cart-item-name",
            product.productName
        );

        const price = createElement(
            "p",
            "cart-item-price",
            formatMoney(Number(product.price))
        );

        details.append(name, price);
        productInfo.append(image, details);

        // NÚT TĂNG GIẢM SỐ LƯỢNG

        const quantityControl = createElement(
            "div",
            "quantity-control"
        );

        const minusButton = createElement(
            "button",
            "quantity-button",
            "−"
        );

        minusButton.type = "button";

        minusButton.setAttribute(
            "aria-label",
            "Giảm số lượng " + product.productName
        );

        minusButton.disabled =
            Number(product.quantity) <= 1;

        minusButton.addEventListener("click", function () {
            changeQuantity(product.productId, -1);
        });

        const quantity = createElement(
            "span",
            "quantity-value",
            product.quantity
        );

        const plusButton = createElement(
            "button",
            "quantity-button",
            "+"
        );

        plusButton.type = "button";

        plusButton.setAttribute(
            "aria-label",
            "Tăng số lượng " + product.productName
        );

        plusButton.addEventListener("click", function () {
            changeQuantity(product.productId, 1);
        });

        quantityControl.append(
            minusButton,
            quantity,
            plusButton
        );

        // THÀNH TIỀN

        const total = createElement(
            "div",
            "cart-item-total"
        );

        const amount = createElement(
            "span",
            "",
            formatMoney(
                Number(product.price) *
                Number(product.quantity)
            )
        );

        const removeButton = createElement(
            "button",
            "remove-item-button",
            "Xóa sản phẩm"
        );

        removeButton.type = "button";

        removeButton.addEventListener("click", function () {
            removeProduct(product.productId);
        });

        total.append(amount, removeButton);

        row.append(
            productInfo,
            quantityControl,
            total
        );

        return row;
    }

    // HIỂN THỊ TOÀN BỘ GIỎ HÀNG

    function renderCart() {

        const cart = getCart();

        cartItems.replaceChildren();

        let quantity = 0;
        let total = 0;

        cart.forEach(function (product) {

            cartItems.appendChild(
                createCartItem(product)
            );

            quantity += Number(product.quantity);

            total +=
                Number(product.price) *
                Number(product.quantity);
        });

        // CẬP NHẬT SỐ LƯỢNG VÀ TỔNG TIỀN

        cartCount.textContent = quantity;

        totalQuantity.textContent = quantity;

        subtotal.textContent = formatMoney(total);

        totalPrice.textContent = formatMoney(total);

        // KIỂM TRA GIỎ HÀNG TRỐNG

        emptyCart.hidden = cart.length !== 0;

        checkoutButton.disabled = cart.length === 0;

        clearCartButton.disabled = cart.length === 0;
    }

    // XÓA TOÀN BỘ GIỎ HÀNG

    clearCartButton.addEventListener("click", function () {

        const confirmed = confirm(
            "Bạn có chắc muốn xóa toàn bộ giỏ hàng?"
        );

        if (confirmed) {
            saveCart([]);
        }
    });

    // THANH TOÁN - CHƯA TÍCH HỢP

    checkoutButton.addEventListener("click", function () {

        const cart = getCart();

        if (cart.length === 0) {
            cartMessage.textContent =
                "Giỏ hàng của bạn đang trống.";
            return;
        }

        window.location.href = "/checkout";
    });

    // ĐỒNG BỘ GIỎ HÀNG GIỮA CÁC TAB

    window.addEventListener("storage", function (event) {

        if (event.key === CART_KEY || event.key === null) {
            renderCart();
        }
    });

    // KHỞI TẠO

    renderCart();

});