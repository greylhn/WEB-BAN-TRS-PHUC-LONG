document.addEventListener("DOMContentLoaded", function () {

    // Chuẩn hóa Unicode tiếng Việt về NFC
    const walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT);
    let node;
    while ((node = walker.nextNode())) {
        node.nodeValue = node.nodeValue.normalize("NFC");
    }

    // TÌM KIẾM SẢN PHẨM
    const searchButton = document.querySelector(".icon-button");
    if (searchButton) {
        searchButton.addEventListener("click", function () {
            const keyword = prompt("Bạn muốn tìm sản phẩm nào?");
            if (keyword && keyword.trim()) {
                window.location.href = "/products?keyword=" + encodeURIComponent(keyword.trim());
            }
        });
    }

    // CUỘN MƯỢT ĐẾN CÁC KHU VỰC
    document.querySelectorAll('a[href^="#"]').forEach(function (link) {
        link.addEventListener("click", function (event) {
            const targetId = this.getAttribute("href");
            if (targetId === "#") return;
            const target = document.querySelector(targetId);
            if (target) {
                event.preventDefault();
                target.scrollIntoView({ behavior: "smooth", block: "start" });
            }
        });
    });

});
