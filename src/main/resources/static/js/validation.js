// =====================================================
// TravelRent — Client-side Real-time Form Validation
// =====================================================

document.addEventListener('DOMContentLoaded', () => {

    // Helper: Show validation error
    function showError(input, message) {
        let errorEl = input.parentElement.querySelector('.validation-error-msg');
        if (!errorEl) {
            errorEl = document.createElement('div');
            errorEl.className = 'validation-error-msg';
            errorEl.style.color = '#ef4444';
            errorEl.style.fontSize = '0.8rem';
            errorEl.style.marginTop = '4px';
            input.parentElement.appendChild(errorEl);
        }
        errorEl.textContent = message;
        input.style.borderColor = '#ef4444';
        input.classList.add('invalid');
    }

    // Helper: Clear validation error
    function clearError(input) {
        const errorEl = input.parentElement.querySelector('.validation-error-msg');
        if (errorEl) {
            errorEl.remove();
        }
        input.style.borderColor = '';
        input.classList.remove('invalid');
    }

    // Regex patterns
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    // List of forms to validate
    const signupForm = document.getElementById('signupForm') || document.querySelector('form[action*="signup"]');
    const profileForm = document.getElementById('profileForm');
    const materielForm = document.querySelector('form[action*="materiels/save"]');

    // Setup signup validation
    if (signupForm) {
        const usernameInput = signupForm.querySelector('#username');
        const emailInput = signupForm.querySelector('#email');
        const passwordInput = signupForm.querySelector('#password');

        if (usernameInput) {
            usernameInput.addEventListener('input', () => {
                const val = usernameInput.value.trim();
                if (val.length < 3) {
                    showError(usernameInput, "Le nom d'utilisateur doit contenir au moins 3 caractères.");
                } else if (val.length > 50) {
                    showError(usernameInput, "Le nom d'utilisateur ne peut pas dépasser 50 caractères.");
                } else {
                    clearError(usernameInput);
                }
            });
        }

        if (emailInput) {
            emailInput.addEventListener('input', () => {
                const val = emailInput.value.trim();
                if (!emailRegex.test(val)) {
                    showError(emailInput, "Veuillez entrer une adresse email valide.");
                } else {
                    clearError(emailInput);
                }
            });
        }

        if (passwordInput) {
            passwordInput.addEventListener('input', () => {
                const val = passwordInput.value;
                if (val.length < 6) {
                    showError(passwordInput, "Le mot de passe doit contenir au moins 6 caractères.");
                } else {
                    clearError(passwordInput);
                }
            });
        }

        signupForm.addEventListener('submit', (e) => {
            let hasErrors = false;
            
            if (usernameInput && (usernameInput.value.trim().length < 3 || usernameInput.value.trim().length > 50)) {
                showError(usernameInput, "Nom d'utilisateur invalide.");
                hasErrors = true;
            }
            if (emailInput && !emailRegex.test(emailInput.value.trim())) {
                showError(emailInput, "Adresse email invalide.");
                hasErrors = true;
            }
            if (passwordInput && passwordInput.value.length < 6) {
                showError(passwordInput, "Mot de passe trop court.");
                hasErrors = true;
            }

            if (hasErrors) {
                e.preventDefault();
                if (window.Toast) {
                    window.Toast.error("Veuillez corriger les erreurs dans le formulaire.");
                }
            }
        });
    }

    // Setup profile validation
    if (profileForm) {
        const emailInput = profileForm.querySelector('#email');

        if (emailInput) {
            emailInput.addEventListener('input', () => {
                const val = emailInput.value.trim();
                if (!emailRegex.test(val)) {
                    showError(emailInput, "Veuillez entrer une adresse email valide.");
                } else {
                    clearError(emailInput);
                }
            });
        }

        profileForm.addEventListener('submit', (e) => {
            if (emailInput && !emailRegex.test(emailInput.value.trim())) {
                showError(emailInput, "Adresse email invalide.");
                e.preventDefault();
            }
        });
    }

    // Setup material form validation
    if (materielForm) {
        const nomInput = materielForm.querySelector('#nom');
        const prixInput = materielForm.querySelector('#prixParJour');
        const stockInput = materielForm.querySelector('#stock');

        if (nomInput) {
            nomInput.addEventListener('input', () => {
                if (!nomInput.value.trim()) {
                    showError(nomInput, "Le nom du matériel est obligatoire.");
                } else {
                    clearError(nomInput);
                }
            });
        }

        if (prixInput) {
            prixInput.addEventListener('input', () => {
                const val = parseFloat(prixInput.value);
                if (isNaN(val) || val <= 0) {
                    showError(prixInput, "Le prix par jour doit être strictement supérieur à 0.");
                } else {
                    clearError(prixInput);
                }
            });
        }

        if (stockInput) {
            stockInput.addEventListener('input', () => {
                const val = parseInt(stockInput.value, 10);
                if (isNaN(val) || val < 0) {
                    showError(stockInput, "Le stock ne peut pas être négatif.");
                } else {
                    clearError(stockInput);
                }
            });
        }

        materielForm.addEventListener('submit', (e) => {
            let hasErrors = false;

            if (nomInput && !nomInput.value.trim()) {
                showError(nomInput, "Nom obligatoire.");
                hasErrors = true;
            }
            if (prixInput && (isNaN(parseFloat(prixInput.value)) || parseFloat(prixInput.value) <= 0)) {
                showError(prixInput, "Prix invalide.");
                hasErrors = true;
            }
            if (stockInput && (isNaN(parseInt(stockInput.value, 10)) || parseInt(stockInput.value, 10) < 0)) {
                showError(stockInput, "Stock invalide.");
                hasErrors = true;
            }

            if (hasErrors) {
                e.preventDefault();
                if (window.Toast) {
                    window.Toast.error("Veuillez corriger les erreurs de saisie.");
                }
            }
        });
    }
});
