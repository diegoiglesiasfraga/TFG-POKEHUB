$(document).ready(function(){
  // Cuando el documento está completamente cargado, se ejecuta este bloque.

  $("#loginForm").submit(function(e){
      // Se añade un manejador al evento 'submit' del formulario con id "loginForm".
      // 'e' representa el objeto del evento.

      e.preventDefault();
      // Previene el comportamiento por defecto del formulario (enviar datos y recargar la página),
      // lo que permite manejar el envío mediante AJAX.

      var usuarioIngresado = $("#usuario").val();
      // Obtiene el valor del input con id "usuario", que contiene el nombre de usuario ingresado.

      var contrasenaIngresada = $("#contrasena").val();
      // Obtiene el valor del input con id "contrasena", que contiene la contraseña ingresada.

      // Carga el archivo JSON con la lista de usuarios mediante una petición AJAX.
      $.getJSON("http://localhost/PokeHub/Servicios/usuarios.json", function(data){
          // Si la petición se realiza con éxito, 'data' contendrá la información del archivo JSON.

          var usuarios = data.usuarios;
          // Se asume que el JSON tiene una propiedad 'usuarios' que es un array de objetos,
          // cada uno representando un usuario con sus credenciales.

          // Se busca en el array 'usuarios' aquel usuario que tenga coincidencia exacta
          // tanto en el nombre de usuario como en la contraseña ingresada.
          var usuarioValido = usuarios.find(function(u){
              return u.usuario === usuarioIngresado && u.contrasena === contrasenaIngresada;
          });

          if(usuarioValido){
              // Si se encontró un usuario válido, se guarda en el almacenamiento local (localStorage)
              // para mantener la sesión activa.
              localStorage.setItem("usuarioActivo", JSON.stringify(usuarioValido));
              // Se redirige al usuario a la página de perfil.
              window.location.href = "perfil.html";
          } else {
              // Si no se encuentra un usuario que coincida, se muestra un mensaje de alerta.
              alert("Credenciales incorrectas. Inténtalo de nuevo.");
          }
      }).fail(function(){
          // Si la petición AJAX falla (por ejemplo, por un error en la conexión o en la ruta del JSON),
          // se muestra un mensaje de alerta.
          alert("Error al cargar la información de usuarios.");
      });
  });
});
