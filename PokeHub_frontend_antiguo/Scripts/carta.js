// Se selecciona el contenedor principal que posee la clase "carta" y se asigna a la constante 'carta'
const carta = document.querySelector('.carta');

// Dentro de ese contenedor, se selecciona la primera imagen y se almacena en la constante 'img'
const img = carta.querySelector('img');

// Se intenta seleccionar, dentro de la "carta", un elemento que tenga la clase "shine", el cual se usará para simular un efecto de brillo
let shine = carta.querySelector('.shine');

// Si no existe aún dicho elemento (es decir, si 'shine' es null), se crea un nuevo div para actuar como capa de brillo
if (!shine) {
    // Se crea un nuevo elemento div
    shine = document.createElement('div');
    // Se añade la clase "shine" a este nuevo div para aplicarle los estilos correspondientes
    shine.classList.add('shine');
    // Se añade el nuevo div al contenedor "carta", incorporándolo al DOM
    carta.appendChild(shine);
}

// Se añade un listener para el evento "mouseenter" sobre la imagen.
// Cuando el cursor ingresa en el área de la imagen, se establece la opacidad del brillo a 0.5, 
// haciendo visible la capa de brillo y dando inicio al efecto interactivo.
img.addEventListener('mouseenter', () => {
    shine.style.opacity = 0.5; 
});

// Se añade un listener para el evento "mousemove" sobre la imagen.
// Este evento se dispara cada vez que el cursor se mueve dentro de la imagen, permitiendo calcular
// la posición relativa del cursor y ajustar en tiempo real la transformación de la imagen y la apariencia del brillo.
img.addEventListener('mousemove', e => {
    // Se obtiene el rectángulo delimitador de la carta, que proporciona la posición y dimensiones del contenedor
    const rect = carta.getBoundingClientRect();
    // Se calcula la posición horizontal del cursor relativa al centro de la carta
    const x = e.clientX - rect.left - rect.width / 2;
    // Se calcula la posición vertical del cursor relativa al centro de la carta
    const y = e.clientY - rect.top - rect.height / 2;

    // Se determina la rotación de la imagen en el eje X y Y. La rotación máxima es de 45 grados
    const rotateX = (y / rect.height) * 90;
    const rotateY = -(x / rect.width) * 90;

    // Se aplica la transformación CSS a la imagen utilizando template literals para insertar los valores calculados
    img.style.transform = `rotateX(${rotateX}deg) rotateY(${rotateY}deg)`;

    // Se calcula la distancia del cursor al centro de la carta utilizando el teorema de Pitágoras
    const distance = Math.sqrt(x * x + y * y);
    // Se calcula la distancia máxima posible desde el centro hasta una esquina del contenedor
    const maxDistance = Math.sqrt((rect.width / 2) ** 2 + (rect.height / 2) ** 2);
    // Se determina la opacidad del brillo en función de la distancia; el efecto se intensifica cuando el cursor está más cerca del centro
    const shineOpacity = 0.5 + (1 - distance / maxDistance) * 0.5;

    // Se actualiza la opacidad de la capa de brillo para ajustar la intensidad del efecto
    shine.style.opacity = shineOpacity;
    // Se establece la posición de fondo del brillo para que se mueva en sincronía con el cursor, generando el efecto de luz
    shine.style.backgroundPosition = `${50 + x / rect.width * 50}% ${50 + y / rect.height * 50}%`;
    // Se vuelve a asignar la opacidad por si se requiere sincronización o corrección del valor
    shine.style.opacity = shineOpacity; 
});

// Se añade un listener para el evento "mouseleave" sobre la imagen.
// Cuando el cursor abandona el área de la imagen, se restablecen la transformación y la opacidad, 
// eliminando el efecto interactivo y retornando la imagen y la capa de brillo a su estado original.
img.addEventListener('mouseleave', () => {
    img.style.transform = 'rotateX(0deg) rotateY(0deg)';
    shine.style.opacity = 0;
});
