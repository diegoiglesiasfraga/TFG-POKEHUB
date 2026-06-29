// Espera a que el DOM esté completamente cargado antes de ejecutar el script
document.addEventListener('DOMContentLoaded', function () {

    // Función que calcula cuántos niveles hay que retroceder en la ruta para acceder correctamente a recursos
    function getRelativePrefix() {
        // Obtiene la ruta actual del archivo, separada por "/"
        // Ejemplo: "/Paginas/Pokemons/archivo.html" → ["", "Paginas", "Pokemons", "archivo.html"]
        var pathParts = window.location.pathname.split("/");

        // Calcula el número de carpetas que hay que retroceder
        // (longitud - 3) porque el primer elemento es vacío y el último es el archivo
        var level = pathParts.length - 3;

        var prefix = "";
        // Construye un string del tipo "../" para moverse hacia arriba en los directorios
        for (var i = 0; i < level; i++) {
            prefix += "../";
        }

        // Devuelve el prefijo
        return prefix;
    }

    // Calcula y guarda el prefijo relativo que se usará para las rutas de imágenes
    var prefix = getRelativePrefix();

    // Referencia al botón de modo (luz/oscuro)
    var toggle = document.getElementById('modo-color');

    // Referencia a la imagen del entrenador
    var trainer = document.getElementById('entrenador');

    // Referencia al elemento <body>, para modificar sus clases
    var body = document.body;

    // Recupera el modo guardado en localStorage; si no hay ninguno, usa "claro" por defecto
    var modoGuardado = localStorage.getItem('modo') || 'claro';

    // Función que actualiza las imágenes del footer según el modo de color
    function actualizarImagenesFooter(modo) {
        // Selecciona todas las imágenes dentro del <footer>
        var imagenesFooter = document.querySelectorAll('footer img');

        // Recorre todas las imágenes
        for (var i = 0; i < imagenesFooter.length; i++) {
            var img = imagenesFooter[i];

            // Obtiene la ruta actual de la imagen
            var srcOriginal = img.getAttribute('src');

            // Elimina el sufijo "-oscuro" si lo tiene, para obtener la versión base de la imagen
            var srcBase = srcOriginal.replace('-oscuro', '');

            // Encuentra el último punto para separar nombre y extensión
            var punto = srcBase.lastIndexOf('.');
            var nombreSinExtension = srcBase.substring(0, punto);
            var extension = srcBase.substring(punto);

            // Según el modo, se asigna la imagen correspondiente
            if (modo === 'oscuro') {
                // Modo oscuro usa imagen base
                img.setAttribute('src', nombreSinExtension + extension);
            } else {
                // Modo claro usa la imagen con sufijo "-oscuro"
                img.setAttribute('src', nombreSinExtension + '-oscuro' + extension);
            }
        }
    }

    // Función que aplica el modo visual: cambia clases, imágenes y llama a la función del footer
    function setMode(modo) {
        if (modo === 'oscuro') {
            // Añade la clase "dark-mode" al body para aplicar estilos oscuros
            body.classList.add('dark-mode');

            // Cambia el icono del botón para mostrar el botón de "modo claro"
            if (toggle) {
                toggle.src = prefix + 'Recursos/Imagenes/General/modo_claro.png';
            }

            // Cambia la imagen del entrenador a la versión para modo oscuro
            if (trainer) {
                trainer.src = prefix + 'Recursos/Imagenes/General/entrenador-pokemon.png';
            }

        } else {
            // Quita la clase "dark-mode" del body para volver al modo claro
            body.classList.remove('dark-mode');

            // Cambia el icono del botón para mostrar el botón de "modo oscuro"
            if (toggle) {
                toggle.src = prefix + 'Recursos/Imagenes/General/modo-oscuro.png';
            }

            // Cambia la imagen del entrenador a la versión para modo claro
            if (trainer) {
                trainer.src = prefix + 'Recursos/Imagenes/General/entrenador-oscuro.png';
            }
        }

        // Actualiza las imágenes del footer según el modo
        actualizarImagenesFooter(modo);
    }

    // Aplica el modo guardado al cargar la página
    setMode(modoGuardado);

    // Si existe el botón de alternancia de modo, añade el evento de clic
    if (toggle) {
        toggle.addEventListener('click', function () {
            // Verifica si el modo actual es oscuro
            var nuevoModo = body.classList.contains('dark-mode') ? 'claro' : 'oscuro';

            // Guarda el nuevo modo en el almacenamiento local
            localStorage.setItem('modo', nuevoModo);

            // Aplica el nuevo modo visual
            setMode(nuevoModo);
        });
    }
});
