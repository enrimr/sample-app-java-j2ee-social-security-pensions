/**
 * Funciones JavaScript para la aplicacion GISS.
 * Validaciones del lado del cliente y utilidades de interfaz.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */

// =============================================================================
// VALIDACIONES DE CAMPOS
// =============================================================================

/**
 * Valida el formato del NIF espanol (8 digitos + 1 letra).
 * Tambien acepta NIE (X/Y/Z + 7 digitos + 1 letra).
 */
function validarNif(campo) {
    var nif = campo.value.trim().toUpperCase();
    if (nif.length == 0) return true; // Validacion de obligatoriedad en servidor

    var patronNif = /^[0-9]{8}[A-Z]$/;
    var patronNie = /^[XYZ][0-9]{7}[A-Z]$/;

    if (!patronNif.test(nif) && !patronNie.test(nif)) {
        campo.style.borderColor = '#CC0000';
        campo.style.backgroundColor = '#fff0f0';
        mostrarTooltipError(campo, 'Formato NIF invalido. Ejemplo: 12345678A');
        return false;
    } else {
        campo.style.borderColor = '#999';
        campo.style.backgroundColor = '#ffffff';
        limpiarTooltip(campo);
        return true;
    }
}

/**
 * Valida el formato del NSS (12 digitos numericos).
 */
function validarNSS(campo) {
    var nss = campo.value.trim().replace(/\s/g, '');
    if (nss.length == 0) return true;

    if (!/^[0-9]{12}$/.test(nss)) {
        campo.style.borderColor = '#CC0000';
        campo.style.backgroundColor = '#fff0f0';
        mostrarTooltipError(campo, 'El NSS debe tener exactamente 12 digitos numericos');
        return false;
    }

    // Validar codigo de provincia (primeros 2 digitos: 01-52)
    var provincia = parseInt(nss.substring(0, 2));
    if (provincia < 1 || provincia > 52) {
        campo.style.borderColor = '#CC0000';
        mostrarTooltipError(campo, 'Codigo de provincia invalido (primeros 2 digitos: 01-52)');
        return false;
    }

    campo.style.borderColor = '#28a745';
    campo.style.backgroundColor = '#f0fff0';
    limpiarTooltip(campo);
    return true;
}

/**
 * Valida una fecha en formato dd/MM/yyyy.
 */
function validarFecha(campo) {
    var fecha = campo.value.trim();
    if (fecha.length == 0) return true;

    var patron = /^(\d{2})\/(\d{2})\/(\d{4})$/;
    var match = fecha.match(patron);

    if (!match) {
        campo.style.borderColor = '#CC0000';
        campo.style.backgroundColor = '#fff0f0';
        mostrarTooltipError(campo, 'Formato de fecha invalido. Debe ser: dd/MM/yyyy');
        return false;
    }

    var dia  = parseInt(match[1], 10);
    var mes  = parseInt(match[2], 10);
    var anyo = parseInt(match[3], 10);

    if (mes < 1 || mes > 12) {
        mostrarTooltipError(campo, 'Mes invalido (01-12)');
        return false;
    }

    var diasEnMes = new Date(anyo, mes, 0).getDate();
    if (dia < 1 || dia > diasEnMes) {
        mostrarTooltipError(campo, 'Dia invalido para el mes indicado');
        return false;
    }

    if (anyo < 1900 || anyo > new Date().getFullYear()) {
        mostrarTooltipError(campo, 'Anyo invalido');
        return false;
    }

    campo.style.borderColor = '#28a745';
    campo.style.backgroundColor = '#f0fff0';
    limpiarTooltip(campo);
    return true;
}

/**
 * Valida un IBAN espanol (ES + 22 digitos).
 */
function validarIBAN(campo) {
    var iban = campo.value.trim().replace(/\s/g, '').toUpperCase();
    if (iban.length == 0) return true;

    if (!/^ES[0-9]{22}$/.test(iban)) {
        campo.style.borderColor = '#CC0000';
        campo.style.backgroundColor = '#fff0f0';
        mostrarTooltipError(campo, 'Formato IBAN invalido. Debe ser: ES seguido de 22 digitos');
        return false;
    }

    campo.style.borderColor = '#28a745';
    campo.style.backgroundColor = '#f0fff0';
    limpiarTooltip(campo);
    return true;
}

/**
 * Valida un codigo postal espanol (5 digitos).
 */
function validarCP(campo) {
    var cp = campo.value.trim();
    if (cp.length == 0) return true;

    if (!/^[0-9]{5}$/.test(cp)) {
        campo.style.borderColor = '#CC0000';
        mostrarTooltipError(campo, 'El codigo postal debe tener 5 digitos');
        return false;
    }

    campo.style.borderColor = '#28a745';
    limpiarTooltip(campo);
    return true;
}

// =============================================================================
// UTILIDADES DE INTERFAZ
// =============================================================================

/**
 * Muestra un mensaje de error junto a un campo de formulario.
 */
function mostrarTooltipError(campo, mensaje) {
    limpiarTooltip(campo);
    var span = document.createElement('span');
    span.id = 'error_' + campo.id;
    span.style.color = '#CC0000';
    span.style.fontSize = '10px';
    span.style.marginLeft = '5px';
    span.appendChild(document.createTextNode(' !! ' + mensaje));
    campo.parentNode.appendChild(span);
}

/**
 * Elimina el tooltip de error de un campo.
 */
function limpiarTooltip(campo) {
    var spanError = document.getElementById('error_' + campo.id);
    if (spanError) {
        spanError.parentNode.removeChild(spanError);
    }
}

/**
 * Confirma una accion critica antes de ejecutar.
 * @param mensaje Texto de confirmacion a mostrar
 * @return boolean
 */
function confirmarAccion(mensaje) {
    return window.confirm(mensaje);
}

/**
 * Muestra/oculta una seccion del formulario.
 * @param idSeccion ID del elemento a mostrar/ocultar
 */
function toggleSeccion(idSeccion) {
    var elem = document.getElementById(idSeccion);
    if (elem) {
        if (elem.style.display == 'none') {
            elem.style.display = '';
        } else {
            elem.style.display = 'none';
        }
    }
}

/**
 * Formatea un numero como importe en euros (formato espanol).
 * Ejemplo: 1234567.89 -> "1.234.567,89"
 */
function formatearEuros(valor) {
    if (isNaN(valor)) return '0,00';
    var partes = parseFloat(valor).toFixed(2).split('.');
    partes[0] = partes[0].replace(/\B(?=(\d{3})+(?!\d))/g, '.');
    return partes.join(',');
}

/**
 * Recalcula el importe neto descontando la retencion IRPF.
 * Usado en el formulario de pagos.
 */
function calcularNeto(importeBrutoId, irpfId, netoId) {
    var bruto = parseFloat(document.getElementById(importeBrutoId).value.replace(',', '.'));
    var irpf  = parseFloat(document.getElementById(irpfId).value.replace(',', '.'));

    if (!isNaN(bruto) && !isNaN(irpf)) {
        var neto = bruto - irpf;
        document.getElementById(netoId).value = formatearEuros(neto);
    }
}

// Inicializacion al cargar la pagina
window.onload = function() {
    // Marcar el menu activo segun la URL actual
    var urlActual = window.location.pathname;
    var enlaces = document.querySelectorAll ? document.querySelectorAll('.menuItems a') : [];
    for (var i = 0; i < enlaces.length; i++) {
        if (urlActual.indexOf(enlaces[i].getAttribute('href')) > -1) {
            enlaces[i].style.fontWeight = 'bold';
            enlaces[i].style.backgroundColor = '#c0d0f0';
        }
    }
};
