(function ($) {
    'use strict';

    const panel = $('#inventario-rest');
    const api = panel.attr('data-api');
    const filas = $('#filas-rest');
    const estado = $('#estado-rest');
    const error = $('#error-rest');
    const formulario = $('#formulario-rest');
    const guardar = $('#guardar-rest');
    const cancelar = $('#cancelar-rest');
    const recargar = $('#recargar-rest');
    const precio = new Intl.NumberFormat('en-US', {minimumFractionDigits: 2, maximumFractionDigits: 2});
    const numericos = new Set(['precio', 'area', 'habitaciones', 'banos']);
    let idEdicion = null;
    let guardando = false;
    let abriendo = false;
    let consultaActiva;

    function informarError(solicitud) {
        error.text(solicitud.responseJSON?.mensaje || 'No se pudo completar la solicitud. Intenta nuevamente.')
            .prop('hidden', false);
    }

    function dibujar(propiedades) {
        filas.empty();
        propiedades.forEach(function (propiedad) {
            const fila = $('<tr>');
            [propiedad.titulo, propiedad.tipo, propiedad.ubicacion, precio.format(propiedad.precio), propiedad.estado]
                .forEach(function (valor) { fila.append($('<td>').text(valor)); });
            if (formulario.length) {
                const editar = $('<button>', {
                    type: 'button', class: 'admin-btn admin-btn-secondary', text: 'Editar',
                    'aria-label': 'Editar ' + propiedad.titulo, 'data-id': propiedad.id
                });
                fila.append($('<td>').append(editar));
            }
            filas.append(fila);
        });
    }

    function consultar(mensaje) {
        if (consultaActiva) consultaActiva.abort();
        recargar.prop('disabled', true);
        error.text('').prop('hidden', true);
        estado.text(mensaje || 'Cargando inventario…');
        consultaActiva = $.ajax({url: api, dataType: 'json'})
            .done(function (propiedades) {
                dibujar(propiedades);
                const cantidad = propiedades.length ? 'Propiedades registradas: ' + propiedades.length : 'No hay propiedades registradas.';
                estado.text(mensaje ? mensaje + ' ' + cantidad : cantidad);
            })
            .fail(function (solicitud, resultado) {
                if (resultado !== 'abort') { estado.text(mensaje || ''); informarError(solicitud); }
            })
            .always(function () { consultaActiva = null; recargar.prop('disabled', false); });
    }

    function modoFormulario(id) {
        idEdicion = id;
        const titulo = id === null ? 'Registrar propiedad' : 'Editar propiedad';
        $('#titulo-formulario-rest').text(titulo);
        guardar.text(id === null ? titulo : 'Guardar cambios');
        cancelar.prop('hidden', id === null);
    }

    function restablecer() {
        formulario[0].reset();
        modoFormulario(null);
    }

    filas.on('click', 'button[data-id]', function () {
        if (guardando || abriendo) return;
        abriendo = true;
        guardar.prop('disabled', true);
        error.text('').prop('hidden', true);
        $.ajax({url: api + '/' + this.dataset.id, dataType: 'json'})
            .done(function (propiedad) {
                Array.from(formulario[0].elements).forEach(function (campo) {
                    if (!campo.name) return;
                    if (campo.type === 'checkbox') campo.checked = propiedad[campo.name];
                    else campo.value = propiedad[campo.name] ?? '';
                });
                modoFormulario(propiedad.id);
                formulario[0].elements.titulo.focus();
            })
            .fail(informarError)
            .always(function () { abriendo = false; guardar.prop('disabled', false); });
    });

    formulario.on('submit', function (evento) {
        evento.preventDefault();
        if (guardando || abriendo) return;
        guardando = true;
        guardar.add(cancelar).prop('disabled', true);
        error.text('').prop('hidden', true);
        const datos = Object.fromEntries(formulario.serializeArray().map(function (campo) {
            return [campo.name, numericos.has(campo.name) ? (campo.value === '' ? null : Number(campo.value)) : campo.value];
        }));
        datos.destacada = formulario[0].elements.destacada.checked;
        const edicion = idEdicion !== null;
        $.ajax({
            url: edicion ? api + '/' + idEdicion : api,
            method: edicion ? 'PUT' : 'POST',
            contentType: 'application/json; charset=UTF-8',
            dataType: 'json',
            headers: {'X-CSRF-Token': panel.attr('data-token')},
            data: JSON.stringify(datos)
        }).done(function () {
            restablecer();
            consultar(edicion ? 'Propiedad actualizada.' : 'Propiedad registrada.');
        }).fail(informarError)
            .always(function () { guardando = false; guardar.add(cancelar).prop('disabled', false); });
    });

    cancelar.on('click', restablecer);
    recargar.on('click', function () { consultar(); });
    guardar.prop('disabled', false);
    consultar();
})(jQuery);
