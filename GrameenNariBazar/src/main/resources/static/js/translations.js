// translations.js
const translations = {
    en: typeof enTranslations !== 'undefined' ? enTranslations : {},
    bn: typeof bnTranslations !== 'undefined' ? bnTranslations : {}
};

let currentLang = localStorage.getItem('site_lang') || 'en';

function setLanguage(lang) {
    if (currentLang !== lang) {
        currentLang = lang;
        localStorage.setItem('site_lang', lang);
        applyTranslations();
        
        // Show language changed toast
        showToast('toast_language_changed');
    }
    
    // Update active class on all matching language switcher buttons across the page
    document.querySelectorAll('.lang-btn').forEach(btn => {
        if(btn.dataset.lang === lang) {
            btn.classList.add('active');
        } else {
            btn.classList.remove('active');
        }
    });
}

function applyTranslations() {
    // Translate text content
    const elements = document.querySelectorAll('[data-i18n]');
    elements.forEach(el => {
        const key = el.getAttribute('data-i18n');
        if(translations[currentLang] && translations[currentLang][key]) {
            // Check if element is an input button/submit
            if (el.tagName === 'INPUT' && (el.type === 'submit' || el.type === 'button')) {
                el.value = translations[currentLang][key];
            } else {
                el.innerText = translations[currentLang][key];
            }
        }
    });

    // Translate placeholders
    const placeholders = document.querySelectorAll('[data-i18n-placeholder]');
    placeholders.forEach(el => {
        const key = el.getAttribute('data-i18n-placeholder');
        if(translations[currentLang] && translations[currentLang][key]) {
            el.setAttribute('placeholder', translations[currentLang][key]);
        }
    });
}

// Global show toast handler (with fallbacks if template does not have custom showToast)
function showToast(translationKey) {
    const message = (translations[currentLang] && translations[currentLang][translationKey]) || translationKey;
    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }
    
    const toast = document.createElement('div');
    toast.className = 'toast';
    toast.innerHTML = `
        <svg width="20" height="20" fill="currentColor" viewBox="0 0 20 20" style="color: var(--accent-color); margin-right: 8px;">
            <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clip-rule="evenodd"></path>
        </svg>
        <span>${message}</span>
    `;
    container.appendChild(toast);
    
    // Trigger reflow
    void toast.offsetWidth;
    toast.classList.add('show');
    
    setTimeout(() => {
        toast.classList.remove('show');
        setTimeout(() => toast.remove(), 400);
    }, 3000);
}

// Initialize on page load
document.addEventListener('DOMContentLoaded', () => {
    applyTranslations();
    
    // Set initial active button
    document.querySelectorAll('.lang-btn').forEach(btn => {
        if(btn.dataset.lang === currentLang) {
            btn.classList.add('active');
        } else {
            btn.classList.remove('active');
        }
    });
});
