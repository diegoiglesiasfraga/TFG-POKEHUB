// Espera a que el documento se cargue completamente antes de ejecutar el código
document.addEventListener('DOMContentLoaded', function() {
  // Selecciona el elemento que contiene la sección de búsqueda avanzada
  var busquedaAvanzadaSection = document.querySelector('.busqueda-avanzada');
  // Selecciona el contenedor que alberga los filtros o contenido de búsqueda avanzada
  var busquedaAvanzadaContent = document.querySelector('.busqueda-avanzada-content');
  // Selecciona el ícono (generalmente una flecha) que indica el estado del panel de búsqueda
  var flechaIcono = document.querySelector('.flecha-icono');

  // Añade un manejador de eventos para cuando se haga clic en la sección de búsqueda avanzada
  busquedaAvanzadaSection.addEventListener('click', function() {
      // Comprueba si el contenedor de filtros no tiene la clase 'show'
      if (busquedaAvanzadaContent.className.indexOf('show') === -1) {
          // Si no la tiene, se añade la clase 'show' para hacer visible el contenido
          busquedaAvanzadaContent.className += ' show';
          // Se añade la clase 'rotated' al ícono para que gire o indique el cambio de estado
          flechaIcono.className += ' rotated';
      } else {
          // Si ya tiene la clase 'show', se remueve para ocultar el contenido
          busquedaAvanzadaContent.className = busquedaAvanzadaContent.className.replace(' show', '');
          // Se remueve la clase 'rotated' del ícono para volver a su estado original
          flechaIcono.className = flechaIcono.className.replace(' rotated', '');
      }
  });
});

/*****************************************************************************************************************/
// Declaración de un array con la lista de habilidades disponibles
var habilidades = [
  "Mar Llamas", "Torrente", "Espesura", "Intimidación", "Presión", "Moxie", "Impulso", "Enjambre", "Nado Rápido", "Absorbe Agua",
  "Absorbe Electricidad", "Pararrayos", "Cuerpo Llama", "Cacofonía", "Cosecha", "Insomnio", "Muda Piel", "Ojos Compuestos", "Frisk",
  "Suerte Extra", "Piel Áspera", "Humedad", "Encanto", "Sincronización", "Ritmo Propio", "Adaptabilidad", "Agallas", "Pies Rápidos",
  "Rompe Moldes", "Bromista", "Corriente de Arena", "Manto Nieve", "Enfoque Interno", "Cabeza Dura", "Atrae Metales", "Inmunidad",
  "Curación Natural", "Desafiante", "Coraza Dura", "Armadura Batalla", "Antisonido", "Levitar", "Clorofila", "Poder Solar",
  "Piel Seca", "Escudo Mágico", "Foco Energía", "Velo Arena", "Cura Lluvia", "Magnet Pull", "Regeneración", "Cura Lluvia"
];

// Función que filtra el array de habilidades en base al texto ingresado por el usuario
function filtrarHabilidades(query) {
  var resultados = [];           // Array donde se almacenarán las habilidades que coinciden
  var texto = query.toLowerCase(); // Convierte el texto de búsqueda a minúsculas para comparación insensible
  // Recorre cada habilidad en el array
  for (var i = 0; i < habilidades.length; i++) {
      // Compara la habilidad actual (convertida a minúsculas) con el texto ingresado
      if (habilidades[i].toLowerCase().indexOf(texto) !== -1) {
          // Si se encuentra una coincidencia, se añade al array de resultados
          resultados.push(habilidades[i]);
      }
  }
  // Retorna el array con las habilidades que coinciden con la búsqueda
  return resultados;
}

// Función que muestra las sugerencias de habilidades en el DOM
function mostrarSugerencias(sugerencias) {
  // Selecciona el contenedor donde se mostrarán las sugerencias (usualmente un div)
  var container = document.getElementById('suggestions');
  // Limpia cualquier sugerencia previa que ya esté mostrada
  container.innerHTML = '';
  // Recorre el array de sugerencias
  for (var i = 0; i < sugerencias.length; i++) {
      // Crea un nuevo elemento div para cada sugerencia
      var div = document.createElement('div');
      // Asigna la clase que estiliza la sugerencia (por ejemplo, con estilos de autocompletado)
      div.className = 'autocomplete-suggestion';
      // Inserta el texto de la habilidad en el div
      div.innerHTML = sugerencias[i];
      // Agrega un evento de clic a cada sugerencia para que, al ser seleccionada, complete el campo de entrada
      div.addEventListener('click', function() {
          // Al hacer clic, se asigna el contenido de la sugerencia al input de habilidades
          document.getElementById('habilidadInput').value = this.innerHTML;
          // Se limpia el contenedor de sugerencias, ocultándolas
          container.innerHTML = '';
      });
      // Agrega el div con la sugerencia al contenedor principal
      container.appendChild(div);
  }
}

// Configura un listener para el campo de entrada de habilidades que se ejecuta cuando el usuario escribe
document.addEventListener('DOMContentLoaded', function() {
  // Selecciona el input donde se ingresan las habilidades
  var input = document.getElementById('habilidadInput');
  // Añade un evento que se dispara en cada cambio en el contenido del input
  input.addEventListener('input', function() {
      var query = input.value;  // Obtiene el texto actual del input
      // Si se ha ingresado al menos un carácter, se filtran las habilidades
      if (query.length > 0) {
          var sugerencias = filtrarHabilidades(query);
          // Muestra las sugerencias resultantes en el contenedor correspondiente
          mostrarSugerencias(sugerencias);
      } else {
          // Si el input está vacío, se limpia el contenedor de sugerencias
          document.getElementById('suggestions').innerHTML = '';
      }
  });
});



  /*****************************************************************************************************************/
//   JQUERY

/*****************************************************************************************************************/
//   JQUERY

// Espera a que el documento se cargue completamente para asegurar que todos los elementos estén disponibles
$(document).ready(function(){
  // Se declara una variable para almacenar el estado de visualización de los Pokémon extra.
  // extraMostrados es true si ya se han añadido y mostrado los Pokémon adicionales.
  var extraMostrados = false;

  // Se define un string que contiene el código HTML de las 4 cartas adicionales de Pokémon.
  // Cada carta se define como un elemento <li> con clase "pokemon-card extra" y se establece
  // el estilo display:none para que inicialmente estén ocultas.
  var nuevosPokemon = '' +
    '<li class="pokemon-card extra" style="display:none;">' +
      '<figure>' +
        '<a href="pokemon/blastoise.html"><img src="../Recursos/Imagenes/Pokemon/blastoise.png" alt="Blastoise"></a>' +
        '<figcaption>' +
          '<div class="pokemon-info">' +
            '<span class="pokemon-number">N.º 0009</span>' +
            '<span class="pokemon-name">Blastoise</span>' +
          '</div>' +
          '<div class="pokemon-types">' +
            '<img src="../Recursos/Imagenes/Tipos/agua.png" width="35" height="35" alt="Agua">' +
          '</div>' +
        '</figcaption>' +
      '</figure>' +
    '</li>' +
    '<li class="pokemon-card extra" style="display:none;">' +
      '<figure>' +
        '<a href="pokemon/caterpie.html"><img src="../Recursos/Imagenes/Pokemon/caterpie.png" alt="Caterpie"></a>' +
        '<figcaption>' +
          '<div class="pokemon-info">' +
            '<span class="pokemon-number">N.º 0010</span>' +
            '<span class="pokemon-name">Caterpie</span>' +
          '</div>' +
          '<div class="pokemon-types">' +
            '<img src="../Recursos/Imagenes/Tipos/bicho.png" width="35" height="35" alt="Bicho">' +
          '</div>' +
        '</figcaption>' +
      '</figure>' +
    '</li>' +
    '<li class="pokemon-card extra" style="display:none;">' +
      '<figure>' +
        '<a href="pokemon/metapod.html"><img src="../Recursos/Imagenes/Pokemon/metapod.png" alt="Metapod"></a>' +
        '<figcaption>' +
          '<div class="pokemon-info">' +
            '<span class="pokemon-number">N.º 0011</span>' +
            '<span class="pokemon-name">Metapod</span>' +
          '</div>' +
          '<div class="pokemon-types">' +
            '<img src="../Recursos/Imagenes/Tipos/bicho.png" width="35" height="35" alt="Bicho">' +
          '</div>' +
        '</figcaption>' +
      '</figure>' +
    '</li>' +
    '<li class="pokemon-card extra" style="display:none;">' +
      '<figure>' +
        '<a href="pokemon/butterfree.html"><img src="../Recursos/Imagenes/Pokemon/butterfree.png" alt="Butterfree"></a>' +
        '<figcaption>' +
          '<div class="pokemon-info">' +
            '<span class="pokemon-number">N.º 0012</span>' +
            '<span class="pokemon-name">Butterfree</span>' +
          '</div>' +
          '<div class="pokemon-types">' +
            '<img src="../Recursos/Imagenes/Tipos/bicho.png" width="35" height="35" alt="Bicho">' +
            '<img src="../Recursos/Imagenes/Tipos/volador.png" width="35" height="35" alt="Volador">' +
          '</div>' +
        '</figcaption>' +
      '</figure>' +
    '</li>';

  // Se añade un listener al elemento con la clase "Mostrar-mas"
  // que se asume es el botón para alternar la visualización de los Pokémon extra.
  $('.Mostrar-mas').on('click', function(){
      // Verifica si los Pokémon extra aún no han sido mostrados
      if (!extraMostrados) {
          // Si no se han mostrado, se añaden al DOM al final del contenedor con clase "pokemon-list"
          // y luego se muestra la lista con un efecto de deslizamiento (slideDown) en 400 milisegundos.
          $(nuevosPokemon).appendTo('.pokemon-list').slideDown(400);
          // Cambia el texto del botón a "Mostrar menos"
          $(this).text('Mostrar menos');
          // Actualiza el estado a true, indicando que los Pokémon extra ya están visibles.
          extraMostrados = true;
      } else {
          // Si ya están mostrados, se ocultan con un efecto de deslizamiento (slideUp) en 400 milisegundos
          // y, una vez completado el efecto, se eliminan del DOM.
          $('.pokemon-list li.extra').slideUp(400, function(){
              $(this).remove();
          });
          // Cambia el texto del botón a "Mostrar más"
          $(this).text('Mostrar más');
          // Actualiza el estado a false, indicando que los Pokémon extra ya no están visibles.
          extraMostrados = false;
      }
  });
});

  
  
