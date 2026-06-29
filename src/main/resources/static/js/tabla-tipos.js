document.addEventListener('DOMContentLoaded', function () {
    const openButton = document.getElementById('open-type-calculator');
    const modal = document.getElementById('type-calculator-modal');

    if (!openButton || !modal) {
        return;
    }

    const closeElements = modal.querySelectorAll('[data-modal-close]');

    syncModalAccessibility();

    openButton.addEventListener('click', function () {
        openModal();
    });

    closeElements.forEach(function (element) {
        element.addEventListener('click', function () {
            closeModal();
        });
    });

    document.addEventListener('keydown', function (event) {
        if (event.key === 'Escape' && modal.classList.contains('is-open')) {
            closeModal();
        }
    });

    function openModal() {
        modal.classList.add('is-open');
        syncModalAccessibility();

        const firstSelect = modal.querySelector('select');
        if (firstSelect) {
            firstSelect.focus();
        }
    }

    function closeModal() {
        modal.classList.remove('is-open');
        syncModalAccessibility();
        openButton.focus();
    }

    function syncModalAccessibility() {
        modal.setAttribute('aria-hidden', modal.classList.contains('is-open') ? 'false' : 'true');
    }
});
