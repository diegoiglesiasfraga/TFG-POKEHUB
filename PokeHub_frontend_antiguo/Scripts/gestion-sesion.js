$(document).ready(function(){
  // Cuando el documento está listo, se ejecuta este bloque de código.

  // Se intenta recuperar la información del usuario activo almacenada en el localStorage.
  // Si no existe, significa que no hay sesión iniciada.
  var usuarioActivo = localStorage.getItem("usuarioActivo");

  // Si no se encuentra ningún usuario activo...
  if(!usuarioActivo){
      // ...se redirige al usuario a la página de inicio de sesión.
      window.location.href = "inicio-sesion.html";
  } else {
      // Si hay un usuario activo, se parsea la cadena JSON almacenada para obtener un objeto JavaScript.
      var usuario = JSON.parse(usuarioActivo);
      
      // Se rellenan los datos del carnet del usuario con la información del objeto usuario.
      // Se añade el nombre del usuario al elemento con id "nombre".
      $("#nombre").append(" " + usuario.nombre);
      // Se añade el género del usuario al elemento con id "genero".
      $("#genero").append(" " + usuario.genero);
      // Se añade la racha del usuario al elemento con id "racha".
      $("#racha").append(" " + usuario.racha);
      // Se añade el correo del usuario al elemento con id "correo".
      $("#correo").append(" " + usuario.correo);
      
      // Si el usuario tiene definida una imagen...
      if(usuario.imagen){
          // ...se actualiza la fuente (src) del elemento con id "imagen-usuario" para mostrar la imagen correspondiente.
          $("#imagen-usuario").attr("src", usuario.imagen);
      }
      
      // Se verifica si el objeto usuario tiene un array de pokémon y si dicho array contiene elementos.
      if(usuario.pokemons && usuario.pokemons.length > 0){
          // Se recorre cada pokémon del array.
          usuario.pokemons.forEach(function(pokemon){
              // Se añade la imagen del pokémon al contenedor con id "imagenesPokemon".
              // Se crea un elemento <img> con la ruta y el atributo alt correspondiente al nombre del pokémon.
              $("#imagenesPokemon").append(
                  '<img src="' + pokemon.imagen + '" alt="' + pokemon.nombre + '">'
              );
              // Se añade el nombre del pokémon como un elemento de lista (<li>) en el contenedor con id "pokemonList".
              $("#pokemonList").append(
                  "<li>" + pokemon.nombre + "</li>"
              );
          });
      }
  }
  
  // Se añade un manejador de eventos al elemento con la clase "logoutLink" (botón o enlace para cerrar sesión).
  $(".logoutLink").click(function(e){
      // Se previene el comportamiento por defecto del clic (por ejemplo, seguir un enlace).
      e.preventDefault();
      // Se elimina la información del usuario activo del localStorage, cerrando la sesión.
      localStorage.removeItem("usuarioActivo");
      // Se redirige al usuario a la página de inicio de sesión.
      window.location.href = "inicio-sesion.html";
  });
});

  