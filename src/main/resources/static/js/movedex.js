document.addEventListener('DOMContentLoaded', function () {
    const busquedaAvanzadaSection = document.querySelector('.busqueda-avanzada');
    const busquedaAvanzadaContent = document.querySelector('.busqueda-avanzada-content');
    const flechaIcono = document.querySelector('.flecha-icono');

    if (!busquedaAvanzadaSection || !busquedaAvanzadaContent || !flechaIcono) {
        return;
    }

    syncAdvancedFiltersState();

    busquedaAvanzadaSection.addEventListener('click', function () {
        busquedaAvanzadaContent.classList.toggle('show');
        syncAdvancedFiltersState();
    });

    function syncAdvancedFiltersState() {
        flechaIcono.classList.toggle('rotated', busquedaAvanzadaContent.classList.contains('show'));
    }
});
