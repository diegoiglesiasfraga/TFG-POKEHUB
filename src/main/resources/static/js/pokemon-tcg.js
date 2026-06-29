document.addEventListener('DOMContentLoaded', function () {
    const advancedToggle = document.querySelector('.busqueda-avanzada');
    const advancedContent = document.querySelector('.busqueda-avanzada-content');
    const arrowIcon = document.querySelector('.flecha-icono');

    if (!advancedToggle || !advancedContent || !arrowIcon) {
        return;
    }

    advancedToggle.addEventListener('click', function () {
        advancedContent.classList.toggle('show');
        arrowIcon.classList.toggle('rotated', advancedContent.classList.contains('show'));
    });
});
