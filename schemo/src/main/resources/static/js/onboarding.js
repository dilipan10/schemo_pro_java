/* SCHEMO onboarding: step wizard, review list, geolocation */

(function () {
    "use strict";

    const INDIAN_STATES = ["Andhra Pradesh", "Arunachal Pradesh", "Assam", "Bihar", "Chhattisgarh",
        "Goa", "Gujarat", "Haryana", "Himachal Pradesh", "Jharkhand", "Karnataka", "Kerala",
        "Madhya Pradesh", "Maharashtra", "Manipur", "Meghalaya", "Mizoram", "Nagaland", "Odisha",
        "Punjab", "Rajasthan", "Sikkim", "Tamil Nadu", "Telangana", "Tripura", "Uttar Pradesh",
        "Uttarakhand", "West Bengal", "Delhi", "Jammu and Kashmir", "Ladakh", "Puducherry"];

    const form = document.getElementById("onboardingForm");
    if (!form) return;

    const steps = Array.from(form.querySelectorAll(".form-step"));
    const prevBtn = document.getElementById("prevBtn");
    const nextBtn = document.getElementById("nextBtn");
    const saveBtn = document.getElementById("saveBtn");
    const badges = Array.from(document.querySelectorAll(".step-badge"));
    const stateSelect = document.getElementById("state");

    // Populate states once, pre-selecting the saved value
    if (stateSelect) {
        const current = stateSelect.getAttribute("data-current") || "";
        INDIAN_STATES.forEach(s => {
            const opt = document.createElement("option");
            opt.value = s; opt.textContent = s;
            if (s === current) opt.selected = true;
            stateSelect.appendChild(opt);
        });
    }

    let current = 1;
    const total = steps.length;

    function show(step) {
        current = Math.min(Math.max(step, 1), total);
        steps.forEach(el => el.classList.toggle("d-none", Number(el.dataset.step) !== current));
        badges.forEach(b => b.classList.toggle("active-badge", Number(b.dataset.step) === current));
        prevBtn.disabled = current === 1;
        nextBtn.classList.toggle("d-none", current === total);
        saveBtn.classList.toggle("d-none", current !== total);
        if (current === total) buildReview();
        // carry the selected state across re-render
    }

    function validateStep() {
        const active = steps[current - 1];
        const inputs = active.querySelectorAll("input, select");
        for (const el of inputs) {
            if (el.checkValidity && !el.checkValidity()) {
                el.reportValidity();
                return false;
            }
        }
        return true;
    }

    function buildReview() {
        const get = id => (document.getElementById(id) || {}).value || "—";
        const rows = [
            ["Full name", get("fullName")],
            ["Age", get("age")],
            ["Gender", get("gender")],
            ["State", get("state")],
            ["District", get("district")],
            ["Annual family income", get("income") ? "₹ " + get("income") : "—"],
            ["Occupation", get("occupation")],
            ["Education", get("education")],
            ["Employment", get("employment")],
            ["Social category", get("category")],
            ["Disability", get("disDetailsWrap").classList.contains("d-none") ? "—" :
                (document.querySelector('input[name="hasDisability"]:checked') || {}).value === "true" ? "Yes" : "No"]
        ];
        const list = document.getElementById("reviewList");
        list.innerHTML = rows.map(r =>
            `<div class="d-flex justify-content-between border-bottom py-1 small">
                 <span class="text-muted">${r[0]}</span><span class="fw-semibold">${r[1]}</span>
             </div>`).join("");
    }

    nextBtn.addEventListener("click", () => { if (validateStep()) show(current + 1); });
    prevBtn.addEventListener("click", () => show(current - 1));
    badges.forEach(b => b.addEventListener("click", () => show(Number(b.dataset.step))));

    // Disability details toggle
    document.querySelectorAll('input[name="hasDisability"]').forEach(radio => {
        radio.addEventListener("change", () => {
            document.getElementById("disDetailsWrap").classList.toggle("d-none", radio.value !== "true" || !radio.checked);
        });
    });

    // Optional geolocation -> state field (explicit permission prompt)
    const geoBtn = document.getElementById("geoBtn");
    const geoMsg = document.getElementById("geoMsg");
    if (geoBtn) {
        geoBtn.addEventListener("click", () => {
            if (!navigator.geolocation) { geoMsg.textContent = "Geolocation is not supported by this browser."; return; }
            geoMsg.textContent = "Requesting your permission…";
            navigator.geolocation.getCurrentPosition(() => {
                // Browser geolocation gives coordinates; mapping them to a state needs a
                // reverse-geocoding service. We only ask permission and prompt the user
                // to confirm the state from the dropdown, keeping privacy intact.
                geoMsg.textContent = "Permission granted. Please confirm your state in the dropdown — we never store your coordinates.";
                stateSelect && stateSelect.focus();
            }, () => {
                geoMsg.textContent = "Permission denied or unavailable. You can select the state manually.";
            }, { timeout: 8000 });
        });
    }

    show(1);
})();
