/* SCHEMO front-end behaviour: theme toggle, sidebar, loading overlay, helpers */

(function () {
    "use strict";

    /* ---------- theme (light / dark) ---------- */
    const THEME_KEY = "schemo-theme";

    function applyTheme(theme) {
        document.documentElement.setAttribute("data-theme", theme);
        const btn = document.querySelector("[data-theme-toggle] .theme-icon");
        if (btn) btn.textContent = theme === "dark" ? "☀️" : "🌙";
        localStorage.setItem(THEME_KEY, theme);
    }

    applyTheme(localStorage.getItem(THEME_KEY) || "light");

    document.addEventListener("click", function (e) {
        const toggle = e.target.closest("[data-theme-toggle]");
        if (toggle) {
            const current = document.documentElement.getAttribute("data-theme");
            applyTheme(current === "dark" ? "light" : "dark");
        }
    });

    /* ---------- dashboard sidebar (mobile) ---------- */
    const sidebar = document.querySelector(".sidebar");
    const backdrop = document.querySelector(".sidebar-backdrop");

    document.addEventListener("click", function (e) {
        if (e.target.closest("[data-sidebar-toggle]") && sidebar) {
            sidebar.classList.add("open");
            if (backdrop) backdrop.classList.add("show");
        }
        if (backdrop && (e.target === backdrop || e.target.closest("[data-sidebar-close]"))) {
            sidebar.classList.remove("open");
            backdrop.classList.remove("show");
        }
    });

    /* ---------- loading overlay for fetch calls ---------- */
    const overlay = document.querySelector(".spinner-overlay");

    window.schemoLoading = function (show) {
        if (overlay) overlay.classList.toggle("show", show);
    };

    /* ---------- tiny JSON helper ---------- */
    window.schemoFetch = async function (url, options) {
        schemoLoading(true);
        try {
            const meta = document.querySelector('meta[name="_csrf"]');
            const header = document.querySelector('meta[name="_csrf_header"]');
            options = options || {};
            if (meta && header) {
                options.headers = Object.assign({}, options.headers || {}, {
                    [header.content]: meta.content,
                    "Content-Type": "application/json"
                });
            } else {
                options.headers = Object.assign({}, options.headers || {}, { "Content-Type": "application/json" });
            }
            const res = await fetch(url, options);
            const data = await res.json().catch(function () { return {}; });
            if (!res.ok) {
                throw new Error(data.message || data.error || ("Request failed: " + res.status));
            }
            return data;
        } finally {
            schemoLoading(false);
        }
    };
})();
