// Espera a que el DOM esté completamente cargado para asegurar que todos los elementos existan
document.addEventListener('DOMContentLoaded', function() {

    // Selecciona el elemento que contiene la sección de búsqueda avanzada usando su clase
    var busquedaAvanzadaSection = document.querySelector('.busqueda-avanzada');
    
    // Selecciona el contenedor que muestra los filtros o contenido adicional de la búsqueda avanzada
    var busquedaAvanzadaContent = document.querySelector('.busqueda-avanzada-content');
    
    // Selecciona el ícono (por ejemplo, una flecha) que indica visualmente el estado del panel de búsqueda
    var flechaIcono = document.querySelector('.flecha-icono');

    // Añade un evento de clic al contenedor de búsqueda avanzada
    busquedaAvanzadaSection.addEventListener('click', function() {
        // Verifica si el contenedor de filtros no tiene la clase "show"
        if (busquedaAvanzadaContent.className.indexOf('show') === -1) {
            // Si la clase "show" no está presente, la añade para mostrar el panel
            busquedaAvanzadaContent.className += ' show';
            // También añade la clase "rotated" al ícono para indicar el cambio (por ejemplo, girar la flecha)
            flechaIcono.className += ' rotated';
        } else {
            // Si el contenedor ya tiene la clase "show", se remueve para ocultar el panel
            busquedaAvanzadaContent.className = busquedaAvanzadaContent.className.replace(' show', '');
            // Se elimina la clase "rotated" del ícono, devolviéndolo a su estado original
            flechaIcono.className = flechaIcono.className.replace(' rotated', '');
        }
    });
});
