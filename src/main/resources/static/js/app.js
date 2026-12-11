/*
 * Comportamiento del navegador (JavaScript sencillo, sin librerías).
 *
 * Idea: en el HTML marcamos los botones con data-accion="algo" y aquí
 * escuchamos los clics en UN solo lugar ("delegación de eventos").
 * Así no hay JavaScript escrito dentro del HTML (la política de seguridad CSP lo prohíbe).
 */
(function () {
  'use strict';

  var raiz = document.documentElement;

  /* ---------- Guardar preferencias (si el navegador lo permite) ---------- */
  function guardar(clave, valor) {
    try { localStorage.setItem(clave, valor); } catch (e) { /* modo privado: se ignora */ }
  }
  function leer(clave) {
    try { return localStorage.getItem(clave); } catch (e) { return null; }
  }

  /* ---------- Tamaño de letra ---------- */
  var MIN = 14, MAX = 28;
  function tamano() { return parseInt(leer('tamLetra') || '18', 10); }
  function aplicarTamano(px) {
    var valor = Math.max(MIN, Math.min(MAX, px));
    raiz.style.setProperty('--tam-base', valor + 'px');
    guardar('tamLetra', String(valor));
  }

  /* ---------- Alto contraste ---------- */
  function aplicarContraste(activo) {
    raiz.classList.toggle('alto-contraste', activo);
    document.querySelectorAll('[data-accion="contraste"]').forEach(function (b) {
      b.setAttribute('aria-pressed', String(activo));
    });
    guardar('altoContraste', activo ? '1' : '0');
  }

  /* ---------- Mensajes de estado ("Enlace copiado") ---------- */
  function avisar(boton, mensaje) {
    var contenedor = boton.closest('.compartir, .acciones') || document;
    var estado = contenedor.querySelector('[data-estado]');
    if (estado) {
      estado.textContent = mensaje;
      setTimeout(function () { estado.textContent = ''; }, 3000);
    }
  }

  /* ---------- Copiar al portapapeles ---------- */
  function copiar(texto, boton) {
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(texto).then(
        function () { avisar(boton, '¡Copiado!'); },
        function () { avisar(boton, 'No se pudo copiar. Selecciona el texto y copia a mano.'); }
      );
    } else {
      avisar(boton, 'Tu navegador no permite copiar con el botón. Selecciona y copia a mano.');
    }
  }

  /* ---------- Un solo "oyente" para todos los botones ---------- */
  document.addEventListener('click', function (evento) {
    var boton = evento.target.closest('[data-accion]');
    if (!boton) { return; }

    switch (boton.getAttribute('data-accion')) {
      case 'letra-mas':
        aplicarTamano(tamano() + 2);
        break;
      case 'letra-menos':
        aplicarTamano(tamano() - 2);
        break;
      case 'contraste':
        aplicarContraste(!raiz.classList.contains('alto-contraste'));
        break;
      case 'imprimir':
        window.print();
        break;
      case 'copiar-enlace':
        copiar(window.location.href, boton);
        break;
      case 'copiar-prompt':
        var destino = document.getElementById(boton.getAttribute('data-destino'));
        if (destino) { copiar(destino.value, boton); }
        break;
      case 'whatsapp':
        // El enlace de WhatsApp se arma con el título y la dirección de la página actual
        var mensaje = (boton.getAttribute('data-titulo') || document.title) + ' · ' + window.location.href;
        boton.setAttribute('href', 'https://wa.me/?text=' + encodeURIComponent(mensaje));
        break; // sin preventDefault: el enlace sigue su camino y abre WhatsApp
    }
  });

  /* ---------- Al cargar: aplicar lo que la persona eligió antes ---------- */
  aplicarTamano(tamano());
  aplicarContraste(leer('altoContraste') === '1');

  /* Si se generó un prompt, llevar el foco al resultado para quien usa lector de pantalla */
  var resultado = document.getElementById('h-resultado');
  if (resultado) { resultado.focus(); }
})();
