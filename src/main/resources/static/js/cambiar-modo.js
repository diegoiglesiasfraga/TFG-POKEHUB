document.addEventListener('DOMContentLoaded', function () {
    const toggleBtn = document.getElementById('modo-toggle');
    const toggleImg = document.getElementById('modo-color');
    const trainer = document.getElementById('entrenador');
    const body = document.body;
    const modoGuardado = localStorage.getItem('modo') || 'claro';

    function actualizarImagenesFooter(modo) {
        const imagenesFooter = document.querySelectorAll('footer img');

        imagenesFooter.forEach(function (img) {
            const srcOriginal = img.getAttribute('src');
            if (!srcOriginal) {
                return;
            }

            const srcBase = srcOriginal.replace('-oscuro', '');
            const punto = srcBase.lastIndexOf('.');
            if (punto === -1) {
                return;
            }

            const nombreSinExtension = srcBase.substring(0, punto);
            const extension = srcBase.substring(punto);

            if (modo === 'oscuro') {
                img.setAttribute('src', srcBase);
            } else {
                img.setAttribute('src', nombreSinExtension + '-oscuro' + extension);
            }
        });
    }

    function setMode(modo) {
        if (modo === 'oscuro') {
            body.classList.add('dark-mode');

            if (toggleImg) {
                toggleImg.src = '/img/General/modo_claro.png';
            }

            if (trainer) {
                trainer.src = '/img/General/entrenador-blanco.png';
            }
        } else {
            body.classList.remove('dark-mode');

            if (toggleImg) {
                toggleImg.src = '/img/General/modo-oscuro.png';
            }

            if (trainer) {
                trainer.src = '/img/General/entrenador-negro.png';
            }
        }

        actualizarImagenesFooter(modo);
    }

    setMode(modoGuardado);

    if (toggleBtn) {
        toggleBtn.addEventListener('click', function () {
            const nuevoModo = body.classList.contains('dark-mode') ? 'claro' : 'oscuro';
            localStorage.setItem('modo', nuevoModo);
            setMode(nuevoModo);
        });
    }
});
