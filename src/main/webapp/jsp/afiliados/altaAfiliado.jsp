<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib uri="http://struts.apache.org/tags-html"  prefix="html"%>
<%@ taglib uri="http://struts.apache.org/tags-bean"  prefix="bean"%>
<%@ taglib uri="http://struts.apache.org/tags-logic" prefix="logic"%>
<%@ page import="com.segsocial.giss.afiliados.model.Afiliado"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <title>GISS - Alta de Afiliado</title>
    <link rel="stylesheet" type="text/css" href="<%=request.getContextPath()%>/css/giss.css">
    <script type="text/javascript" src="<%=request.getContextPath()%>/js/giss.js"></script>
</head>
<body>

<%@ include file="../common/header.jsp" %>

<div id="contenidoPrincipal">

    <h2>Alta de Nuevo Afiliado</h2>
    <p>Complete todos los campos obligatorios (<span class="obligatorio">*</span>) para registrar
    el alta de un nuevo ciudadano en el sistema de la Seguridad Social.</p>

    <!-- Mensajes de confirmacion -->
    <logic:messagesPresent message="true">
        <div class="mensajeConfirmacion">
            <html:messages id="msg" message="true">
                <p><strong>&#10003; <bean:write name="msg"/></strong></p>
            </html:messages>
            <% String nssAsignado = (String) request.getAttribute("nssAsignado"); %>
            <% if (nssAsignado != null) { %>
                <p>N&uacute;mero de Seguridad Social asignado: <strong><%= nssAsignado %></strong></p>
                <p>Conserve este n&uacute;mero para cualquier tr&aacute;mite con la Seguridad Social.</p>
            <% } %>
        </div>
    </logic:messagesPresent>

    <!-- Errores de validacion -->
    <logic:messagesPresent>
        <div class="mensajeError">
            <html:errors/>
        </div>
    </logic:messagesPresent>

    <html:form action="/afiliados/alta" method="post" styleClass="formGiss">

        <!-- SECCION 1: DATOS DE IDENTIFICACION -->
        <fieldset>
            <legend>Datos de Identificaci&oacute;n</legend>
            <table cellpadding="5" cellspacing="0" border="0" class="formTable">
                <tr>
                    <td class="labelCell"><label for="nif"><span class="obligatorio">*</span> NIF/NIE:</label></td>
                    <td class="inputCell">
                        <html:text property="nif" styleId="nif" size="10" maxlength="9"
                                   styleClass="inputText" onblur="validarNif(this)"/>
                        <span class="ayuda">(8 d&iacute;gitos + letra, ej: 12345678A)</span>
                    </td>
                </tr>
                <tr>
                    <td class="labelCell"><label for="nombre"><span class="obligatorio">*</span> Nombre:</label></td>
                    <td class="inputCell">
                        <html:text property="nombre" styleId="nombre" size="30" maxlength="50"
                                   styleClass="inputText"/>
                    </td>
                </tr>
                <tr>
                    <td class="labelCell"><label for="apellido1"><span class="obligatorio">*</span> Primer apellido:</label></td>
                    <td class="inputCell">
                        <html:text property="apellido1" styleId="apellido1" size="30" maxlength="50"
                                   styleClass="inputText"/>
                    </td>
                </tr>
                <tr>
                    <td class="labelCell"><label for="apellido2">Segundo apellido:</label></td>
                    <td class="inputCell">
                        <html:text property="apellido2" styleId="apellido2" size="30" maxlength="50"
                                   styleClass="inputText"/>
                    </td>
                </tr>
                <tr>
                    <td class="labelCell"><label for="fechaNacimiento"><span class="obligatorio">*</span> Fecha de nacimiento:</label></td>
                    <td class="inputCell">
                        <html:text property="fechaNacimiento" styleId="fechaNacimiento" size="10" maxlength="10"
                                   styleClass="inputText" onblur="validarFecha(this)"/>
                        <span class="ayuda">(dd/MM/yyyy)</span>
                    </td>
                </tr>
                <tr>
                    <td class="labelCell"><label><span class="obligatorio">*</span> Sexo:</label></td>
                    <td class="inputCell">
                        <html:radio property="sexo" value="H"/> Hombre &nbsp;
                        <html:radio property="sexo" value="M"/> Mujer
                    </td>
                </tr>
                <tr>
                    <td class="labelCell"><label for="nacionalidad">Nacionalidad:</label></td>
                    <td class="inputCell">
                        <html:select property="nacionalidad" styleId="nacionalidad" styleClass="selectGiss">
                            <html:option value="ESP">Espa&ntilde;ola</html:option>
                            <html:option value="EUR">Unión Europea</html:option>
                            <html:option value="OTR">Otra</html:option>
                        </html:select>
                    </td>
                </tr>
                <tr>
                    <td class="labelCell"><label for="estadoCivil">Estado civil:</label></td>
                    <td class="inputCell">
                        <html:select property="estadoCivil" styleId="estadoCivil" styleClass="selectGiss">
                            <html:option value="">-- Seleccione --</html:option>
                            <html:option value="SOLTERO">Soltero/a</html:option>
                            <html:option value="CASADO">Casado/a</html:option>
                            <html:option value="VIUDO">Viudo/a</html:option>
                            <html:option value="DIVORCIADO">Divorciado/a</html:option>
                            <html:option value="SEPARADO">Separado/a</html:option>
                        </html:select>
                    </td>
                </tr>
            </table>
        </fieldset>

        <!-- SECCION 2: DATOS DE DOMICILIO -->
        <fieldset>
            <legend>Datos de Domicilio y Padr&oacute;n</legend>
            <table cellpadding="5" cellspacing="0" border="0" class="formTable">
                <tr>
                    <td class="labelCell"><label for="domicilio">Domicilio:</label></td>
                    <td class="inputCell">
                        <html:text property="domicilio" styleId="domicilio" size="50" maxlength="200"
                                   styleClass="inputTextLargo"/>
                    </td>
                </tr>
                <tr>
                    <td class="labelCell"><label for="municipioPadron"><span class="obligatorio">*</span> Municipio de padr&oacute;n:</label></td>
                    <td class="inputCell">
                        <html:text property="municipioPadron" styleId="municipioPadron" size="30" maxlength="100"
                                   styleClass="inputText"/>
                    </td>
                </tr>
                <tr>
                    <td class="labelCell"><label for="provinciaPadron">Provincia:</label></td>
                    <td class="inputCell">
                        <html:text property="provinciaPadron" styleId="provinciaPadron" size="30" maxlength="50"
                                   styleClass="inputText"/>
                    </td>
                </tr>
                <tr>
                    <td class="labelCell"><label for="codigoPostalPadron">C&oacute;digo postal:</label></td>
                    <td class="inputCell">
                        <html:text property="codigoPostalPadron" styleId="codigoPostalPadron" size="7" maxlength="5"
                                   styleClass="inputText" onblur="validarCP(this)"/>
                        <span class="ayuda">(5 d&iacute;gitos)</span>
                    </td>
                </tr>
            </table>
        </fieldset>

        <!-- SECCION 3: DATOS DE CONTACTO -->
        <fieldset>
            <legend>Datos de Contacto</legend>
            <table cellpadding="5" cellspacing="0" border="0" class="formTable">
                <tr>
                    <td class="labelCell"><label for="email">Correo electr&oacute;nico:</label></td>
                    <td class="inputCell">
                        <html:text property="email" styleId="email" size="40" maxlength="100"
                                   styleClass="inputText"/>
                        <span class="ayuda">(Necesario para notificaciones electr&oacute;nicas)</span>
                    </td>
                </tr>
                <tr>
                    <td class="labelCell"><label for="telefonoFijo">Tel&eacute;fono fijo:</label></td>
                    <td class="inputCell">
                        <html:text property="telefonoFijo" styleId="telefonoFijo" size="15" maxlength="15"
                                   styleClass="inputText"/>
                    </td>
                </tr>
                <tr>
                    <td class="labelCell"><label for="telefonoMovil">Tel&eacute;fono m&oacute;vil:</label></td>
                    <td class="inputCell">
                        <html:text property="telefonoMovil" styleId="telefonoMovil" size="15" maxlength="15"
                                   styleClass="inputText"/>
                    </td>
                </tr>
            </table>
        </fieldset>

        <!-- SECCION 4: DATOS DE AFILIACION -->
        <fieldset>
            <legend>Datos de Afiliaci&oacute;n</legend>
            <table cellpadding="5" cellspacing="0" border="0" class="formTable">
                <tr>
                    <td class="labelCell"><label for="regimen"><span class="obligatorio">*</span> R&eacute;gimen:</label></td>
                    <td class="inputCell">
                        <html:select property="regimen" styleId="regimen" styleClass="selectGiss">
                            <html:option value="">-- Seleccione r&eacute;gimen --</html:option>
                            <html:option value="GENERAL">R&eacute;gimen General</html:option>
                            <html:option value="AUTONOMOS">R&eacute;gimen Especial Aut&oacute;nomos (RETA)</html:option>
                            <html:option value="AGRARIO">R&eacute;gimen Especial Agrario</html:option>
                            <html:option value="EMPLEADOS_HOGAR">R&eacute;gimen Empleados del Hogar</html:option>
                        </html:select>
                    </td>
                </tr>
                <tr>
                    <td class="labelCell"><label for="iban">IBAN (cuenta bancaria):</label></td>
                    <td class="inputCell">
                        <html:text property="iban" styleId="iban" size="28" maxlength="24"
                                   styleClass="inputText" onblur="validarIBAN(this)"/>
                        <span class="ayuda">(ES + 22 d&iacute;gitos, sin espacios. Ej: ES2100190049...)</span>
                    </td>
                </tr>
            </table>
        </fieldset>

        <!-- BOTONES -->
        <div class="botones">
            <html:submit styleClass="botonPrincipal">
                Registrar Alta
            </html:submit>
            &nbsp;&nbsp;
            <html:reset styleClass="botonSecundario">
                Limpiar formulario
            </html:reset>
            &nbsp;&nbsp;
            <html:button property="volver" styleClass="botonSecundario"
                         onclick="history.back()">
                Cancelar
            </html:button>
        </div>

    </html:form>

</div><!-- contenidoPrincipal -->

<%@ include file="../common/footer.jsp" %>

</body>
</html>
