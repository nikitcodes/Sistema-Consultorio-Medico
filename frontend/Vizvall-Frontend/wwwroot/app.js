/**
 * VIZVALL CLINICAL SYSTEM - BOOTSTRAP INTERACTIVE ENHANCEMENTS
 * Dynamic UI behaviors, live filtering, and component initializers
 */

(function () {
    'use strict';

    window.Vizvall = window.Vizvall || {};


    window.Vizvall.getTheme = function () {
        return document.documentElement.getAttribute('data-bs-theme') || localStorage.getItem('theme') || 'light';
    };

    window.Vizvall.setTheme = function (theme) {
        document.documentElement.setAttribute('data-bs-theme', theme);
        localStorage.setItem('theme', theme);
        window.dispatchEvent(new CustomEvent('vizvall-theme-change', { detail: { theme: theme } }));
        return theme;
    };

    window.Vizvall.toggleTheme = function () {
        var currentTheme = window.Vizvall.getTheme();
        var nextTheme = currentTheme === 'dark' ? 'light' : 'dark';
        window.Vizvall.setTheme(nextTheme);
        return nextTheme;
    };


    function setupLiveTableSearch() {
        const searchInputs = document.querySelectorAll('input[placeholder*="Buscar"], input[placeholder*="buscar"]');
        
        searchInputs.forEach(input => {
            if (input.dataset.vzSearchBound) return;
            input.dataset.vzSearchBound = 'true';

            input.addEventListener('input', function (e) {
                const query = e.target.value.toLowerCase().trim();
                const card = input.closest('.card') || document;
                const table = card.querySelector('table');
                if (!table) return;

                const rows = table.querySelectorAll('tbody tr');
                let matchesCount = 0;

                rows.forEach(row => {
                    if (row.classList.contains('vz-no-results-row')) return;
                    if (row.querySelector('td[colspan]')) return;

                    const text = row.innerText.toLowerCase();
                    if (query === '' || text.includes(query)) {
                        row.style.display = '';
                        matchesCount++;
                    } else {
                        row.style.display = 'none';
                    }
                });

                let noResultRow = table.querySelector('.vz-no-results-row');
                if (matchesCount === 0 && query !== '' && rows.length > 0) {
                    if (!noResultRow) {
                        const colCount = table.querySelectorAll('thead th').length || 5;
                        noResultRow = document.createElement('tr');
                        noResultRow.className = 'vz-no-results-row';
                        noResultRow.innerHTML = `
                            <td colspan="${colCount}" class="text-center text-muted py-4">
                                <i class="bi bi-search fs-3 d-block mb-2 text-secondary opacity-50"></i>
                                <span>No se encontraron registros que coincidan con "<strong>${escapeHtml(query)}</strong>"</span>
                            </td>
                        `;
                        table.querySelector('tbody').appendChild(noResultRow);
                    } else {
                        noResultRow.style.display = '';
                        noResultRow.querySelector('strong').textContent = query;
                    }
                } else if (noResultRow) {
                    noResultRow.style.display = 'none';
                }
            });
        });
    }

    function escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }

    function syncSidebarWithRoute() {
        const path = window.location.pathname.toLowerCase();
        let targetCollapseId = null;

        if (path.startsWith('/paciente')) {
            targetCollapseId = 'menuPaciente';
        } else if (path.startsWith('/enfermeria')) {
            targetCollapseId = 'menuEnfermeria';
        } else if (path.startsWith('/medico')) {
            targetCollapseId = 'menuMedico';
        } else if (path.startsWith('/admin')) {
            targetCollapseId = 'menuAdmin';
        }

        if (targetCollapseId && typeof bootstrap !== 'undefined') {
            const collapseEl = document.getElementById(targetCollapseId);
            if (collapseEl && !collapseEl.classList.contains('show')) {
                const bsCollapse = bootstrap.Collapse.getOrCreateInstance(collapseEl, { toggle: false });
                bsCollapse.show();
            }
        }
    }

    function setupMobileSidebarAutoClose() {
        const sidebar = document.getElementById('sidebarOffcanvas');
        if (!sidebar) return;

        const links = sidebar.querySelectorAll('a.nav-link');
        links.forEach(link => {
            if (link.dataset.vzCloseBound) return;
            link.dataset.vzCloseBound = 'true';

            link.addEventListener('click', () => {
                if (window.innerWidth < 992 && typeof bootstrap !== 'undefined') {
                    const bsOffcanvas = bootstrap.Offcanvas.getInstance(sidebar);
                    if (bsOffcanvas) {
                        bsOffcanvas.hide();
                    }
                }
            });
        });
    }

    function initBootstrapComponents() {
        if (typeof bootstrap === 'undefined') return;

        const tooltips = document.querySelectorAll('[data-bs-toggle="tooltip"]');
        tooltips.forEach(el => bootstrap.Tooltip.getOrCreateInstance(el));

        const popovers = document.querySelectorAll('[data-bs-toggle="popover"]');
        popovers.forEach(el => bootstrap.Popover.getOrCreateInstance(el));
    }

    function ensureToastContainer() {
        let container = document.getElementById('vzToastContainer');
        if (!container) {
            container = document.createElement('div');
            container.id = 'vzToastContainer';
            container.className = 'toast-container position-fixed bottom-0 end-0 p-3';
            container.style.zIndex = '1090';
            document.body.appendChild(container);
        }
        return container;
    }

    window.Vizvall.showToast = function (message, type = 'success') {
        if (typeof bootstrap === 'undefined') return;
        const container = ensureToastContainer();

        const toastEl = document.createElement('div');
        toastEl.className = 'toast align-items-center border-0 shadow-lg';
        toastEl.setAttribute('role', 'alert');
        toastEl.setAttribute('aria-live', 'assertive');
        toastEl.setAttribute('aria-atomic', 'true');

        let bgClass = 'text-bg-success';
        let icon = 'bi-check-circle-fill';
        if (type === 'danger' || type === 'error') {
            bgClass = 'text-bg-danger';
            icon = 'bi-exclamation-triangle-fill';
        } else if (type === 'info') {
            bgClass = 'text-bg-primary';
            icon = 'bi-info-circle-fill';
        }

        toastEl.classList.add(bgClass);
        toastEl.innerHTML = `
            <div class="d-flex">
                <div class="toast-body d-flex align-items-center gap-2">
                    <i class="bi ${icon} fs-5"></i>
                    <span>${escapeHtml(message)}</span>
                </div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Cerrar"></button>
            </div>
        `;

        container.appendChild(toastEl);
        const bsToast = new bootstrap.Toast(toastEl, { delay: 4000 });
        bsToast.show();

        toastEl.addEventListener('hidden.bs.toast', () => {
            toastEl.remove();
        });
    };

    window.Vizvall.downloadBase64File = function (fileName, contentType, base64Data) {
        const byteCharacters = atob(base64Data);
        const byteNumbers = new Array(byteCharacters.length);
        for (let i = 0; i < byteCharacters.length; i++) {
            byteNumbers[i] = byteCharacters.charCodeAt(i);
        }
        const byteArray = new Uint8Array(byteNumbers);
        const blob = new Blob([byteArray], { type: contentType });
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = fileName;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        setTimeout(() => URL.revokeObjectURL(url), 1000);
    };

    function setupButtonFeedback() {
        document.querySelectorAll('form').forEach(form => {
            if (form.dataset.vzFormBound) return;
            form.dataset.vzFormBound = 'true';

            form.addEventListener('submit', () => {
                const submitBtn = form.querySelector('button[type="submit"]');
                if (submitBtn && !submitBtn.disabled) {
                    const originalText = submitBtn.innerHTML;
                    submitBtn.innerHTML = `
                        <span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span>
                        <span>Procesando...</span>
                    `;
                    setTimeout(() => {
                        submitBtn.innerHTML = originalText;
                    }, 1200);
                }
            });
        });
    }

    function initialize() {
        setupLiveTableSearch();
        syncSidebarWithRoute();
        setupMobileSidebarAutoClose();
        initBootstrapComponents();
        setupButtonFeedback();
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initialize);
    } else {
        initialize();
    }

    window.addEventListener('popstate', () => {
        setTimeout(initialize, 100);
    });

    const observer = new MutationObserver((mutations) => {
        let shouldInit = false;
        for (const mutation of mutations) {
            if (mutation.addedNodes.length > 0) {
                shouldInit = true;
                break;
            }
        }
        if (shouldInit) {
            setupLiveTableSearch();
            setupMobileSidebarAutoClose();
            initBootstrapComponents();
        }
    });

    observer.observe(document.body, { childList: true, subtree: true });

})();
