document.addEventListener("DOMContentLoaded", function () {

    const CART_KEY = "phuclong_cart";
    let isSubmitting = false;
    let orderCompleted = false;

    // ==============================
    // KHAI BÁO CÁC PHẦN TỬ HTML
    // ==============================

    const checkoutForm = document.getElementById("checkoutForm");
    const checkoutItems = document.getElementById("checkoutItems");
    const checkoutEmpty = document.getElementById("checkoutEmpty");
    const checkoutQuantity = document.getElementById("checkoutQuantity");
    const checkoutSubtotal = document.getElementById("checkoutSubtotal");
    const checkoutTotal = document.getElementById("checkoutTotal");
    const cartCount = document.getElementById("cartCount");
    const placeOrderButton = document.getElementById("placeOrderButton");
    const checkoutMessage = document.getElementById("checkoutMessage");

    // ==============================
    // LẤY DỮ LIỆU GIỎ HÀNG
    // ==============================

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

    // ==============================
    // ĐỊNH DẠNG TIỀN VIỆT NAM
    // ==============================

    function formatMoney(amount) {

        return new Intl.NumberFormat("vi-VN")
            .format(amount) + " đ";

    }

    // ==============================
    // TẠO PHẦN TỬ HTML
    // ==============================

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

    // ==============================
    // HIỂN THỊ THÔNG BÁO
    // ==============================

    function showMessage(message, type) {

        checkoutMessage.textContent = message;

        checkoutMessage.className = type;

    }

    // ==============================
    // HIỂN THỊ SẢN PHẨM
    // ==============================

    function createCheckoutItem(product) {

        const item = createElement(
            "article",
            "checkout-item"
        );

        const imageContainer = createElement(
            "div",
            "checkout-item-image"
        );

        function showPlaceholder() {

            imageContainer.textContent = "PHÚC LONG";

        }

        if (product.imageUrl) {

            const image = document.createElement("img");

            image.alt = product.productName;

            image.addEventListener(
                "error",
                showPlaceholder,
                { once: true }
            );

            image.src = product.imageUrl;

            imageContainer.appendChild(image);

        } else {

            showPlaceholder();

        }

        const info = createElement(
            "div",
            "checkout-item-info"
        );

        const name = createElement(
            "h3",
            "",
            product.productName
        );

        const quantity = createElement(
            "p",
            "",
            "Số lượng: " + product.quantity
        );

        info.append(name, quantity);

        const amount = createElement(
            "strong",
            "checkout-item-price",
            formatMoney(
                Number(product.price) *
                Number(product.quantity)
            )
        );

        item.append(
            imageContainer,
            info,
            amount
        );

        return item;

    }

    // ==============================
    // HIỂN THỊ TOÀN BỘ ĐƠN HÀNG
    // ==============================

    function renderCheckout() {

        const cart = getCart();

        checkoutItems.replaceChildren();

        let quantity = 0;
        let total = 0;

        cart.forEach(function (product) {

            checkoutItems.appendChild(
                createCheckoutItem(product)
            );

            quantity += Number(product.quantity);

            total +=
                Number(product.price) *
                Number(product.quantity);

        });

        cartCount.textContent = quantity;

        checkoutQuantity.textContent =
            quantity + " sản phẩm";

        checkoutSubtotal.textContent =
            formatMoney(total);

        checkoutTotal.textContent =
            formatMoney(total);

        checkoutEmpty.hidden = cart.length !== 0;

        placeOrderButton.disabled =
            cart.length === 0;

    }

    // ==============================
    // HIỂN THỊ LỖI Ô NHẬP
    // ==============================

    function setFieldError(fieldId, message) {

        const field = document.getElementById(fieldId);

        const error = document.getElementById(
            fieldId + "Error"
        );

        field.classList.remove("valid");

        field.classList.add("invalid");

        field.setAttribute("aria-invalid", "true");

        if (error) {

            error.textContent = message;

        }
    }

    // ==============================
    // ĐÁNH DẤU Ô NHẬP HỢP LỆ
    // ==============================

    function setFieldValid(fieldId) {

        const field = document.getElementById(fieldId);

        const error = document.getElementById(
            fieldId + "Error"
        );

        field.classList.remove("invalid");

        field.classList.add("valid");

        field.setAttribute("aria-invalid", "false");

        if (error) {

            error.textContent = "";

        }
    }

    // ==============================
    // XÓA TRẠNG THÁI KIỂM TRA
    // ==============================

    function resetField(fieldId) {

        const field = document.getElementById(fieldId);

        const error = document.getElementById(
            fieldId + "Error"
        );

        field.classList.remove("invalid", "valid");

        field.removeAttribute("aria-invalid");

        if (error) {

            error.textContent = "";

        }
    }

    // ==============================
    // KIỂM TRA HỌ VÀ TÊN
    // ==============================

    function validateName(value) {

        const name = value.trim()
            .normalize("NFC")
            .replace(/\s+/g, " ");

        // Kiểm tra bỏ trống

        if (name === "") {

            return "Vui lòng nhập họ và tên.";

        }

        // Kiểm tra độ dài

        if (name.length < 2 || name.length > 100) {

            return "Họ và tên phải từ 2 đến 100 ký tự.";

        }

        // Chỉ chấp nhận chữ cái và dấu phân cách hợp lệ

        const namePattern =
            /^[\p{L}\p{M}]+(?:[ '\u2019-][\p{L}\p{M}]+)*$/u;

        if (!namePattern.test(name)) {

            return "Họ tên không được chứa số hoặc ký tự đặc biệt không hợp lệ.";

        }

        // Kiểm tra họ và tên đầy đủ

        const words = name.split(/\s+/);

        if (words.length < 2) {

            return "Vui lòng nhập họ và tên đầy đủ.";

        }

        // Phát hiện ký tự lặp bất thường

        if (/(.)\1{3,}/iu.test(name)) {

            return "Vui lòng kiểm tra lại họ và tên.";

        }

        return "";

    }

    // ==============================
    // KIỂM TRA SỐ ĐIỆN THOẠI
    // ==============================

    function validatePhone(value) {

        const phone = value.trim()
            .replace(/[\s.-]/g, "");

        if (phone === "") {

            return "Vui lòng nhập số điện thoại.";

        }

        // Chấp nhận số điện thoại Việt Nam
        // Bắt đầu bằng 0 hoặc +84

        const phonePattern =
            /^(0[35789]\d{8}|\+84[35789]\d{8})$/;

        if (!phonePattern.test(phone)) {

            return "Số điện thoại di động không đúng định dạng.";

        }

        return "";

    }

    // ==============================
    // KIỂM TRA ĐỊA CHỈ GIAO HÀNG
    // ==============================

    function validateAddress(value) {

        const address = value.trim()
            .normalize("NFC");

        // Kiểm tra bỏ trống

        if (address === "") {

            return "Vui lòng nhập địa chỉ giao hàng.";

        }

        // Kiểm tra độ dài tối thiểu

        if (address.length < 10) {

            return "Vui lòng nhập địa chỉ giao hàng đầy đủ.";

        }

        // Kiểm tra độ dài tối đa

        if (address.length > 255) {

            return "Địa chỉ không được vượt quá 255 ký tự.";

        }

        // Địa chỉ phải chứa chữ cái

        if (!/\p{L}/u.test(address)) {

            return "Địa chỉ giao hàng không hợp lệ.";

        }

        // Kiểm tra ký tự được phép

        const addressPattern =
            /^[\p{L}\p{M}\p{N}\s,./()'’#-]+$/u;

        if (!addressPattern.test(address)) {

            return "Địa chỉ chứa ký tự không hợp lệ.";

        }

        // Kiểm tra mức độ đầy đủ của địa chỉ

        const words = address.split(/[\s,]+/)
            .filter(word => word.length > 0);

        if (words.length < 3) {

            return "Vui lòng bổ sung đường, khu vực hoặc tỉnh/thành phố.";

        }

        // Phát hiện ký tự lặp bất thường

        if (/(\p{L})\1{4,}/iu.test(address)) {

            return "Vui lòng kiểm tra lại địa chỉ.";

        }

        return "";

    }

    // ==============================
    // KIỂM TRA GHI CHÚ
    // ==============================

    function validateNote(value) {

        if (value.length > 500) {

            return "Ghi chú không được vượt quá 500 ký tự.";

        }

        return "";

    }

    // ==============================
    // KIỂM TRA TỪNG Ô NHẬP
    // ==============================

    function validateField(fieldId, validator) {

        const field = document.getElementById(fieldId);

        const errorMessage = validator(field.value);

        if (errorMessage) {

            setFieldError(fieldId, errorMessage);

            return false;

        }

        // Ghi chú không bắt buộc

        if (
            fieldId === "note" &&
            field.value.trim() === ""
        ) {

            resetField(fieldId);

        } else {

            setFieldValid(fieldId);

        }

        return true;

    }

    // ==============================
    // KIỂM TRA TOÀN BỘ FORM
    // ==============================

    function validateCustomer() {

        const nameValid = validateField(
            "customerName",
            validateName
        );

        const phoneValid = validateField(
            "phone",
            validatePhone
        );

        const addressValid = validateField(
            "deliveryAddress",
            validateAddress
        );

        const noteValid = validateField(
            "note",
            validateNote
        );

        const isValid =
            nameValid &&
            phoneValid &&
            addressValid &&
            noteValid;

        if (!isValid) {

            showMessage(
                "Vui lòng kiểm tra và sửa các thông tin không hợp lệ.",
                "error"
            );

            const firstInvalid =
                checkoutForm.querySelector(".invalid");

            if (firstInvalid) {

                firstInvalid.focus();

            }
        }

        return isValid;

    }

    // ==============================
    // KIỂM TRA DỮ LIỆU KHI NHẬP
    // ==============================

    const validationFields = [

        {
            id: "customerName",
            validator: validateName
        },

        {
            id: "phone",
            validator: validatePhone
        },

        {
            id: "deliveryAddress",
            validator: validateAddress
        },

        {
            id: "note",
            validator: validateNote
        }

    ];

    validationFields.forEach(function (item) {

        const field =
            document.getElementById(item.id);

        // Kiểm tra khi rời khỏi ô nhập

        field.addEventListener("blur", function () {

            validateField(
                item.id,
                item.validator
            );

        });

        // Kiểm tra lại khi sửa nội dung

        field.addEventListener("input", function () {

            if (
                field.classList.contains("invalid") ||
                field.classList.contains("valid")
            ) {

                validateField(
                    item.id,
                    item.validator
                );

            }

            showMessage("", "");

        });

    });

    // ==============================
    // TẠO DỮ LIỆU JSON ĐƠN HÀNG
    // ==============================

    function createOrderData(customer, cart) {

        return {

            customerName: customer.customerName,

            phone: customer.phone,

            deliveryAddress: customer.deliveryAddress,

            note: customer.note,

            items: cart.map(function (product) {

                return {

                    productId: Number(product.productId),

                    quantity: Number(product.quantity)

                };

            })

        };

    }

    // ==============================
    // XỬ LÝ NÚT ĐẶT HÀNG
    // ==============================

   checkoutForm.addEventListener("submit", async function (event) {

        event.preventDefault();
        if (isSubmitting || orderCompleted) {
        return;
        }

        showMessage("", "");

        const cart = getCart();

        // Kiểm tra giỏ hàng

        if (cart.length === 0) {

            showMessage(
                "Giỏ hàng của bạn đang trống.",
                "error"
            );

            return;

        }

        // Kiểm tra toàn bộ thông tin khách hàng

        if (!validateCustomer()) {

            return;

        }

        // Lấy thông tin khách hàng

        const customer = {

            customerName:
                document.getElementById("customerName")
                    .value.trim()
                    .normalize("NFC")
                    .replace(/\s+/g, " "),

            phone:
                document.getElementById("phone")
                    .value.trim()
                    .replace(/[\s.-]/g, ""),

            deliveryAddress:
                document.getElementById("deliveryAddress")
                    .value.trim()
                    .normalize("NFC"),

            note:
                document.getElementById("note")
                    .value.trim()

        };

        // Chuẩn bị dữ liệu đơn hàng

        const orderData = createOrderData(
            customer,
            cart
        );

        const orderJson = JSON.stringify(orderData);

        // ==============================
// GỬI ĐƠN HÀNG ĐẾN BACKEND
// ==============================

isSubmitting = true;

const originalText = placeOrderButton.textContent;

placeOrderButton.disabled = true;
placeOrderButton.textContent = "Đang xử lý...";

try {

    // Lấy CSRF Token
    const csrfToken = document.querySelector(
        'meta[name="_csrf"]'
    ).content;

    const csrfHeader = document.querySelector(
        'meta[name="_csrf_header"]'
    ).content;

    // Gửi yêu cầu tạo đơn hàng
    const response = await fetch("/api/orders", {

        method: "POST",

        headers: {
            "Content-Type": "application/json",
            [csrfHeader]: csrfToken
        },

        body: orderJson

    });

    // Kiểm tra phiên đăng nhập
    if (
        response.redirected ||
        response.status === 401 ||
        response.status === 403
    ) {

        showMessage(
            "Phiên đăng nhập không hợp lệ. Vui lòng đăng nhập lại.",
            "error"
        );

        return;
    }

    // Nhận dữ liệu phản hồi từ Backend
    const result = await response.json();

    // Xử lý lỗi từ Backend
    if (!response.ok) {

        const errorMessage =
            Object.values(result.fieldErrors || {}).join(" ") ||
            result.message ||
            "Đặt hàng thất bại. Vui lòng thử lại.";

        showMessage(errorMessage, "error");

        return;
    }

    // Kiểm tra mã đơn hàng
    if (!result.orderId) {

        showMessage(
            "Chưa nhận được mã đơn hàng. Vui lòng kiểm tra trước khi đặt lại.",
            "error"
        );

        return;
    }

    // ==============================
    // ĐẶT HÀNG THÀNH CÔNG
    // ==============================

    orderCompleted = true;

    // Xóa giỏ hàng sau khi tạo đơn thành công
    localStorage.removeItem(CART_KEY);

    // Cập nhật giao diện giỏ hàng
    renderCheckout();

    // Xóa thông tin trong biểu mẫu
    checkoutForm.reset();

    // Lấy trạng thái đơn hàng
    const status =
        result.statusLabel ||
        result.orderStatus ||
        "Chờ xác nhận";

    // Hiển thị thông báo thành công
    showMessage(
        "Đặt hàng thành công! " +
        "Mã đơn hàng: #" + result.orderId +
        " | Trạng thái: " + status +
        " | Tổng tiền: " + formatMoney(result.totalAmount),
        "success"
    );

    placeOrderButton.textContent = "Đã đặt hàng";

} catch (error) {

    console.error("Lỗi xử lý đơn hàng:", error);

    showMessage(
        "Chưa nhận được xác nhận từ máy chủ. Vui lòng kiểm tra đơn hàng trước khi đặt lại.",
        "error"
    );

} finally {

    isSubmitting = false;

    // Cho phép đặt lại nếu chưa thành công
    if (!orderCompleted) {

        placeOrderButton.disabled = getCart().length === 0;
        placeOrderButton.textContent = originalText;

    }

}

    });

    // ==============================
    // ĐỒNG BỘ GIỎ HÀNG GIỮA CÁC TAB
    // ==============================

    window.addEventListener("storage", function (event) {

        if (
            event.key === CART_KEY ||
            event.key === null
        ) {

            renderCheckout();

            showMessage("", "");

        }

    });

    // ==============================
    // KHỞI TẠO TRANG CHECKOUT
    // ==============================

    renderCheckout();

});