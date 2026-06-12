// =====================================================
// TravelRent — Toast Notification System
// =====================================================

const ToastManager = (() => {
    let container;

    function getContainer() {
        if (!container) {
            container = document.createElement('div');
            container.id = 'toast-container';
            document.body.appendChild(container);
        }
        return container;
    }

    function show(message, type = 'info', duration = 4000) {
        const icons = {
            success: '✅',
            error:   '❌',
            warning: '⚠️',
            info:    'ℹ️'
        };

        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        toast.innerHTML = `
            <span class="toast-icon">${icons[type] || icons.info}</span>
            <span class="toast-msg">${message}</span>
            <button class="toast-close" onclick="this.parentElement.remove()">✕</button>
        `;

        toast.addEventListener('click', () => hideToast(toast));

        getContainer().appendChild(toast);

        setTimeout(() => hideToast(toast), duration);

        return toast;
    }

    function hideToast(toast) {
        toast.classList.add('hiding');
        setTimeout(() => toast.remove(), 300);
    }

    return {
        success: (msg, dur) => show(msg, 'success', dur),
        error:   (msg, dur) => show(msg, 'error', dur),
        warning: (msg, dur) => show(msg, 'warning', dur),
        info:    (msg, dur) => show(msg, 'info', dur)
    };
})();

// Auto-detect flash messages from URL params on page load
document.addEventListener('DOMContentLoaded', () => {
    const params = new URLSearchParams(window.location.search);

    if (params.has('success'))       ToastManager.success('Opération réussie !');
    if (params.has('error'))         ToastManager.error('Une erreur est survenue.');
    if (params.has('deleted'))       ToastManager.success('Supprimé avec succès !');
    if (params.has('retourSuccess')) ToastManager.success('Retour enregistré avec succès !');
    if (params.has('cancelSuccess')) ToastManager.success('Réservation annulée.');
    if (params.has('signupSuccess')) ToastManager.success('Compte créé ! Connectez-vous.');
    if (params.has('logout'))        ToastManager.info('Déconnexion réussie.');
    if (params.has('profileSaved'))  ToastManager.success('Profil mis à jour !');
});

// Expose globally
window.Toast = ToastManager;
