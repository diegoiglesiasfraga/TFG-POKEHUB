// Array global para almacenar los nombres de Pokémon extraídos del XML
let pokemons = [];

// Función para cargar y parsear el archivo XML con la lista de Pokémon
function cargarPokemons() {
  // Se realiza una petición fetch al archivo XML que contiene la lista de Pokémon
  fetch('http://localhost/PokeHub/Servicios/pokemons.xml')
    .then(response => {
      // Se verifica que la respuesta sea exitosa
      if (!response.ok) {
        throw new Error("Error al cargar el archivo XML");
      }
      // Se convierte la respuesta en texto
      return response.text();
    })
    .then(data => {
      // Se crea un objeto DOMParser para transformar el texto recibido en un documento XML
      const parser = new DOMParser();
      const xmlDoc = parser.parseFromString(data, "text/xml");
      // Se obtienen todos los nodos <pokemon> del documento XML
      const pokemonNodes = xmlDoc.getElementsByTagName("pokemon");
      // Se recorre cada nodo y se extrae el contenido del primer <name> de cada uno
      for (let node of pokemonNodes) {
        const name = node.getElementsByTagName("name")[0].textContent;
        // Se añade el nombre al array global 'pokemons'
        pokemons.push(name);
      }
    })
    .catch(error => console.error("Error al cargar XML:", error));
}

// Función para configurar la lógica de autocompletado en cada campo de entrada
function configurarAutocompletar() {
  // Se define el número máximo de sugerencias a mostrar
  const MAX_SUGGESTIONS = 5;
  // Se seleccionan todos los inputs de tipo texto que están dentro de un contenedor con la clase "autocomplete"
  const inputs = document.querySelectorAll('.autocomplete input[type="text"]');
  
  // Se configura el autocompletado para cada input encontrado
  inputs.forEach(input => {
    // Se asume que el contenedor de sugerencias es el elemento siguiente al input
    const suggestionsContainer = input.nextElementSibling;
    // Se inicializa el índice de selección a -1 (ninguna opción seleccionada)
    input.selectedIndex = -1;
    // Se asegura que el input esté vacío al cargar la página
    input.value = "";

    // Al escribir en el input, se muestran las sugerencias filtradas
    input.addEventListener('input', function() {
      // Se obtiene el valor del input en minúsculas para la comparación
      const query = this.value.toLowerCase();
      // Se limpia el contenedor de sugerencias
      suggestionsContainer.innerHTML = "";
      // Se reinicia el índice de selección
      input.selectedIndex = -1;

      // Si el input está vacío, se limpian también las imágenes asociadas y se finaliza la función
      if (query === "") {
        const index = input.id.replace('pokemon', '');
        const imagenes = document.querySelectorAll(`.pokemon-img[data-index="${index}"]`);
        imagenes.forEach(img => {
          img.src = "";
          img.alt = "";
        });
        return;
      }
      
      // Se filtra el array global 'pokemons' para obtener aquellos nombres que empiezan con el query ingresado
      let matches = pokemons.filter(pokemon => pokemon.toLowerCase().startsWith(query));
      // Se limita el número de sugerencias mostradas al máximo definido
      matches = matches.slice(0, MAX_SUGGESTIONS);
      
      // Se crea y añade un elemento de sugerencia por cada coincidencia encontrada
      matches.forEach(match => {
        const suggestionItem = document.createElement("div");
        suggestionItem.classList.add("suggestion");
        suggestionItem.textContent = match;
        suggestionsContainer.appendChild(suggestionItem);
        // Al hacer clic en una sugerencia, se completa el input, se limpian las sugerencias y se obtiene la imagen del Pokémon
        suggestionItem.addEventListener("click", function() {
          input.value = match;
          suggestionsContainer.innerHTML = "";
          obtenerImagenPokemon(match, input.id);
        });
      });
    });
    
    // Se configura la navegación por teclado (flechas y Enter) en el input
    input.addEventListener('keydown', function(e) {
      // Se obtienen todas las sugerencias actualmente mostradas
      const suggestionItems = suggestionsContainer.querySelectorAll('.suggestion');
      if (suggestionItems.length === 0) return;
      
      if (e.key === 'ArrowDown') {
        // Al presionar la flecha hacia abajo, se incrementa el índice de selección
        e.preventDefault();
        input.selectedIndex = (input.selectedIndex + 1) % suggestionItems.length;
        updateSelection(suggestionItems, input.selectedIndex);
      } else if (e.key === 'ArrowUp') {
        // Al presionar la flecha hacia arriba, se decrementa el índice de selección
        e.preventDefault();
        input.selectedIndex = (input.selectedIndex - 1 + suggestionItems.length) % suggestionItems.length;
        updateSelection(suggestionItems, input.selectedIndex);
      } else if (e.key === 'Enter') {
        // Al presionar Enter, se selecciona la sugerencia actualmente resaltada
        if (input.selectedIndex > -1) {
          e.preventDefault();
          const selectedSuggestion = suggestionItems[input.selectedIndex];
          input.value = selectedSuggestion.textContent;
          suggestionsContainer.innerHTML = "";
          obtenerImagenPokemon(selectedSuggestion.textContent, input.id);
          input.selectedIndex = -1;
        }
      }
    });
    
    // Función auxiliar para actualizar visualmente la selección de sugerencias
    function updateSelection(items, selectedIndex) {
      items.forEach((item, index) => {
        if (index === selectedIndex) {
          item.classList.add('selected');
        } else {
          item.classList.remove('selected');
        }
      });
    }
  });
}

// Función para obtener la imagen del Pokémon usando la PokeAPI
function obtenerImagenPokemon(nombre, inputId) {
  // Se extrae el índice asociado al input (por ejemplo, "pokemon1" se transforma en "1")
  const index = inputId.replace('pokemon', '');
  
  // Se realiza una petición fetch a la API de PokeAPI para obtener los datos del Pokémon
  fetch(`https://pokeapi.co/api/v2/pokemon/${nombre.toLowerCase()}`)
    .then(response => {
      // Se verifica que la respuesta sea correcta
      if (!response.ok) throw new Error("Pokémon no encontrado");
      return response.json();
    })
    .then(data => {
      // Se obtiene la URL de la imagen frontal del Pokémon
      const imagenUrl = data.sprites.front_default;
      // Se seleccionan todas las imágenes asociadas al input mediante el atributo data-index
      const imagenes = document.querySelectorAll(`.pokemon-img[data-index="${index}"]`);
      // Se actualiza la fuente y el atributo alt de cada imagen encontrada
      imagenes.forEach(imgElement => {
        imgElement.src = imagenUrl;
        imgElement.alt = nombre;
        imgElement.style.display = "";
      });
    })
    .catch(error => console.error("Error al obtener la imagen:", error));
}

// Al cargar la página, se ejecuta el siguiente bloque de código:
document.addEventListener("DOMContentLoaded", () => {
  // Se limpian todos los inputs de autocompletado para asegurarse que estén vacíos
  document.querySelectorAll('.autocomplete input[type="text"]').forEach(input => input.value = "");
  // Se carga el archivo XML y se parsea para llenar el array global 'pokemons'
  cargarPokemons();
  // Se configura la funcionalidad de autocompletado en los inputs
  configurarAutocompletar();
});
