document.addEventListener("DOMContentLoaded", function () {
    // 1. Toggle show/hide password without blocking paste or autofill
    document.querySelectorAll("[data-toggle-password]").forEach(function (button) {
        button.addEventListener("click", function () {
            const targetId = button.getAttribute("data-toggle-password");
            const input = document.getElementById(targetId);
            if (!input) return;

            const isHidden = input.type === "password";
            input.type = isHidden ? "text" : "password";
            button.setAttribute("aria-pressed", String(isHidden));
            button.textContent = isHidden ? "Ẩn" : "Hiện";
            button.setAttribute("aria-label", isHidden ? "Ẩn mật khẩu" : "Hiện mật khẩu");
        });
    });

    // 2. Sync ARIA invalid/describedby states after user interaction and prevent double-submit
    document.querySelectorAll("form.auth-form").forEach(function (form) {
        const inputs = Array.from(form.querySelectorAll("input"));
        const submitBtn = form.querySelector('button[type="submit"]');

        function syncFieldState(input, markInteracted) {
            const errorId = input.getAttribute("data-error");
            const baseDescribedBy = (input.getAttribute("data-hint") || "").trim();
            const isValid = input.checkValidity();

            if (!isValid && markInteracted) {
                input.classList.add("user-invalid-fallback");
                input.setAttribute("aria-invalid", "true");
                if (errorId) {
                    input.setAttribute(
                        "aria-describedby",
                        baseDescribedBy ? baseDescribedBy + " " + errorId : errorId
                    );
                }
            } else if (isValid) {
                input.classList.remove("user-invalid-fallback");
                input.removeAttribute("aria-invalid");
                if (baseDescribedBy) {
                    input.setAttribute("aria-describedby", baseDescribedBy);
                } else {
                    input.removeAttribute("aria-describedby");
                }
            }
        }

        inputs.forEach(function (input) {
            input.addEventListener("blur", function () {
                if (input.value.trim() !== "" || input.classList.contains("user-invalid-fallback")) {
                    syncFieldState(input, true);
                }
            });

            input.addEventListener("input", function () {
                if (input.checkValidity()) {
                    syncFieldState(input, false);
                }
            });

            input.addEventListener("invalid", function () {
                syncFieldState(input, true);
            });
        });

        form.addEventListener("submit", function (event) {
            let firstInvalid = null;
            inputs.forEach(function (input) {
                syncFieldState(input, true);
                if (!input.checkValidity() && !firstInvalid) {
                    firstInvalid = input;
                }
            });

            if (firstInvalid) {
                event.preventDefault();
                firstInvalid.focus();
                return;
            }

            if (submitBtn) {
                submitBtn.disabled = true;
            }
        });
    });
});
