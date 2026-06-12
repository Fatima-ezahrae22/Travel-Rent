// =====================================================
// TravelRent — App JS (animations, UI enhancements)
// =====================================================

document.addEventListener('DOMContentLoaded', () => {

    // ===== Animate elements on scroll =====
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('visible');
                observer.unobserve(entry.target);
            }
        });
    }, { threshold: 0.1 });

    document.querySelectorAll('.animate-on-scroll').forEach(el => {
        observer.observe(el);
    });

    // ===== Admin Sidebar Toggle (mobile) =====
    const menuToggle = document.getElementById('sidebar-toggle');
    const sidebar    = document.querySelector('.admin-sidebar');
    if (menuToggle && sidebar) {
        menuToggle.addEventListener('click', () => {
            sidebar.classList.toggle('open');
        });
        // Close on outside click
        document.addEventListener('click', (e) => {
            if (sidebar.classList.contains('open') &&
                !sidebar.contains(e.target) &&
                e.target !== menuToggle) {
                sidebar.classList.remove('open');
            }
        });
    }

    // ===== Active sidebar link =====
    const currentPath = window.location.pathname;
    document.querySelectorAll('.sidebar-link').forEach(link => {
        const href = link.getAttribute('href');
        if (href && currentPath.startsWith(href) && href !== '/') {
            link.classList.add('active');
        }
    });

    // ===== Active user nav link =====
    document.querySelectorAll('.user-navbar-link').forEach(link => {
        const href = link.getAttribute('href');
        if (href && currentPath.startsWith(href) && href !== '/') {
            link.classList.add('active');
        }
    });

    // ===== Counter animations (KPI cards) =====
    document.querySelectorAll('[data-count]').forEach(el => {
        const target  = parseInt(el.getAttribute('data-count'), 10);
        const duration = 1200;
        const start    = performance.now();

        const tick = (now) => {
            const elapsed  = now - start;
            const progress = Math.min(elapsed / duration, 1);
            const eased    = 1 - Math.pow(1 - progress, 3);
            el.textContent = Math.round(eased * target).toLocaleString('fr-FR');
            if (progress < 1) requestAnimationFrame(tick);
        };
        requestAnimationFrame(tick);
    });

    // ===== Image preview in materiel form =====
    const imageUrlInput = document.getElementById('imageUrl');
    const imagePreview  = document.getElementById('imagePreview');

    if (imageUrlInput && imagePreview) {
        const updatePreview = () => {
            const url = imageUrlInput.value.trim();
            if (url) {
                imagePreview.src = url;
                imagePreview.style.display = 'block';
                imagePreview.onerror = () => { imagePreview.style.display = 'none'; };
            } else {
                imagePreview.style.display = 'none';
            }
        };
        imageUrlInput.addEventListener('input', updatePreview);
        updatePreview();
    }

    // ===== Confirm dialogs =====
    document.querySelectorAll('[data-confirm]').forEach(el => {
        el.addEventListener('click', (e) => {
            const msg = el.getAttribute('data-confirm');
            if (!confirm(msg)) e.preventDefault();
        });
    });

    // ===== Auto dismiss alerts =====
    document.querySelectorAll('.alert[data-auto-dismiss]').forEach(alert => {
        const delay = parseInt(alert.getAttribute('data-auto-dismiss')) || 5000;
        setTimeout(() => {
            alert.style.transition = 'opacity 0.5s ease';
            alert.style.opacity = '0';
            setTimeout(() => alert.remove(), 500);
        }, delay);
    });

    // ===== Stagger card animations =====
    document.querySelectorAll('.materiel-card, .kpi-card, .reservation-item').forEach((card, i) => {
        card.style.animationDelay = `${i * 0.06}s`;
        card.classList.add('animate-fadeInUp');
    });

});
