<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib uri="http://struts.apache.org/tags-html"  prefix="html"%>
<%@ taglib uri="http://struts.apache.org/tags-logic" prefix="logic"%>
<%@ taglib uri="http://struts.apache.org/tags-bean"  prefix="bean"%>
<%@ page import="com.segsocial.giss.afiliados.model.Afiliado"%>
<%@ page import="java.util.List"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <title>GISS - Consulta de Afiliados</title>
    <link rel="stylesheet" type="text/css" href="<%=request.getContextPath()%>/css/giss.css">
    <script type="text/javascript" src="<%=request.getContextPath()%>/js/giss.js"></script>
</head>
<body>

<%@ include file="../common/header.jsp" %>

<div id="contenidoPrincipal">

    <h2>Consulta de Afiliados</h2>

    <!-- Errores -->
    <logic:messagesPresent>
        <div class="mensajeError">
            <html:errors/>
        </div>
    </logic:messagesPresent>

    <!-- Formulario de búsqueda -->
    <html:form action="/afiliados/consulta" method="get" styleClass="formGiss">
        <fieldset>
            <legend>Criterios de B&uacute;squeda</legend>
            <table cellpadding="5" cellspacing="0" border="0" class="formTable">
                <tr>
                    <td class="labelCell">
                        <label for="criterio">Buscar por:</label>
                    </td>
                    <td class="inputCell">
                        <select name="criterio" id="criterio" class="selectGiss"
                                onchange="document.getElementById('valor').value=''">
                            <option value="nss">N&uacute;mero de Seguridad Social (NSS)</option>
                            <option value="nif">NIF / NIE</option>
                            <option value="municipio">Municipio</option>
                        </select>
                    </td>
                </tr>
                <tr>
                    <td class="labelCell">
                        <label for="valor">Valor a buscar:</label>
                    </td>
                    <td class="inputCell">
                        <input type="text" name="valor" id="valor" size="30" maxlength="100"
                               class="inputText" value="<%=request.getParameter("valor") != null ? request.getParameter("valor") : ""%>"/>
                        <span class="ayuda">Introduzca el valor seg&uacute;n el criterio seleccionado</span>
                    </td>
                </tr>
            </table>
        </fieldset>
        <div class="botones">
            <input type="submit" value="Buscar" class="botonPrincipal"/>
            &nbsp;&nbsp;
            <input type="reset" value="Limpiar" class="botonSecundario"/>
        </div>
    </html:form>

    <!-- Resultado: detalle de un afiliado -->
    <%
        Afiliado afiliadoDetalle = (Afiliado) request.getAttribute("afiliado");
        if (afiliadoDetalle != null) {
    %>
    <div class="seccion">
        <h3>Datos del Afiliado</h3>
        <table class="tablaInfo" border="1" cellpadding="5" width="100%">
            <tr>
                <td class="labelCell"><strong>NSS:</strong></td>
                <td><%= afiliadoDetalle.getNss() %></td>
                <td class="labelCell"><strong>NIF:</strong></td>
                <td><%= afiliadoDetalle.getNif() %></td>
            </tr>
            <tr>
                <td class="labelCell"><strong>Nombre:</strong></td>
                <td colspan="3"><%= afiliadoDetalle.getNombreCompleto() %></td>
            </tr>
            <tr>
                <td class="labelCell"><strong>Fecha Nacimiento:</strong></td>
                <td><%= afiliadoDetalle.getFechaNacimiento() != null ?
                    new java.text.SimpleDateFormat("dd/MM/yyyy").format(afiliadoDetalle.getFechaNacimiento()) : "" %></td>
                <td class="labelCell"><strong>Sexo:</strong></td>
                <td><%= afiliadoDetalle.getSexo() %></td>
            </tr>
            <tr>
                <td class="labelCell"><strong>Domicilio:</strong></td>
                <td colspan="3">
                    <%= afiliadoDetalle.getDomicilio() %>,
                    <%= afiliadoDetalle.getMunicipio() %>
                    (<%= afiliadoDetalle.getCodigoPostal() %>)
                    - <%= afiliadoDetalle.getProvincia() %>
                </td>
            </tr>
            <tr>
                <td class="labelCell"><strong>Régimen:</strong></td>
                <td><%= afiliadoDetalle.getRegimen() %></td>
                <td class="labelCell"><strong>Estado:</strong></td>
                <td>
                    <span class="<%= "ALTA".equals(afiliadoDetalle.getEstado()) ? "estadoActivo" :
                                     afiliadoDetalle.getEstado().startsWith("BAJA") ? "estadoError" : "estadoPausado" %>">
                        <%= afiliadoDetalle.getEstado() %>
                    </span>
                </td>
            </tr>
            <tr>
                <td class="labelCell"><strong>Fecha Alta:</strong></td>
                <td><%= afiliadoDetalle.getFechaAlta() != null ?
                    new java.text.SimpleDateFormat("dd/MM/yyyy").format(afiliadoDetalle.getFechaAlta()) : "" %></td>
                <td class="labelCell"><strong>Tel&eacute;fono:</strong></td>
                <td><%= afiliadoDetalle.getTelefono() != null ? afiliadoDetalle.getTelefono() : "" %></td>
            </tr>
        </table>

        <div class="botones">
            <a href="<%=request.getContextPath()%>/afiliados/modificacion.do?nss=<%= afiliadoDetalle.getNss() %>">
                <input type="button" value="Modificar datos" class="botonSecundario"/>
            </a>
            &nbsp;&nbsp;
            <a href="<%=request.getContextPath()%>/pensiones/consulta.do?nss=<%= afiliadoDetalle.getNss() %>">
                <input type="button" value="Ver pensiones" class="botonSecundario"/>
            </a>
            &nbsp;&nbsp;
            <a href="<%=request.getContextPath()%>/cotizaciones/historial.do?nss=<%= afiliadoDetalle.getNss() %>">
                <input type="button" value="Historial laboral" class="botonSecundario"/>
            </a>
        </div>
    </div>
    <% } %>

    <!-- Resultado: lista de afiliados -->
    <%
        List listaAfiliados = (List) request.getAttribute("listaAfiliados");
        if (listaAfiliados != null && !listaAfiliados.isEmpty()) {
    %>
    <div class="seccion">
        <h3>Resultados de la b&uacute;squeda (<%= listaAfiliados.size() %> afiliados)</h3>
        <table class="tablaListado" border="1" cellpadding="5" cellspacing="0" width="100%">
            <thead>
                <tr class="cabecera">
                    <th>NSS</th>
                    <th>NIF</th>
                    <th>Nombre</th>
                    <th>Municipio</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
            <%
                for (int i = 0; i < listaAfiliados.size(); i++) {
                    Afiliado af = (Afiliado) listaAfiliados.get(i);
            %>
            <tr class="<%= i % 2 == 0 ? "filaImpar" : "filaPar" %>">
                <td><%= af.getNss() %></td>
                <td><%= af.getNif() %></td>
                <td><%= af.getNombreCompleto() %></td>
                <td><%= af.getMunicipio() %></td>
                <td class="<%= "ALTA".equals(af.getEstado()) ? "estadoActivo" : "estadoError" %>">
                    <%= af.getEstado() %></td>
                <td>
                    <a href="<%=request.getContextPath()%>/afiliados/consulta.do?criterio=nss&valor=<%= af.getNss() %>">
                        [Ver]
                    </a>
                </td>
            </tr>
            <% } %>
            </tbody>
        </table>
    </div>
    <% } else if (listaAfiliados != null && listaAfiliados.isEmpty()) { %>
    <div class="mensajeInfo">
        <p>No se encontraron afiliados con los criterios de b&uacute;squeda indicados.</p>
    </div>
    <% } %>

</div>

<%@ include file="../common/footer.jsp" %>

</body>
</html>
