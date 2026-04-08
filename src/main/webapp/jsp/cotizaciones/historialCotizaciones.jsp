<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib uri="http://struts.apache.org/tags-html"  prefix="html"%>
<%@ taglib uri="http://struts.apache.org/tags-logic" prefix="logic"%>
<%@ page import="com.segsocial.giss.cotizaciones.model.Cotizacion"%>
<%@ page import="com.segsocial.giss.common.util.ImporteUtil"%>
<%@ page import="java.util.List"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <title>GISS - Historial de Cotizaciones</title>
    <link rel="stylesheet" type="text/css" href="<%=request.getContextPath()%>/css/giss.css">
</head>
<body>

<%@ include file="../common/header.jsp" %>

<div id="contenidoPrincipal">

    <h2>Historial de Cotizaciones (Vida Laboral)</h2>

    <%
        String nssConsultado = (String) request.getAttribute("nssConsultado");
        Integer totalMeses = (Integer) request.getAttribute("totalMesesCotizados");
    %>

    <% if (nssConsultado != null) { %>
    <div class="mensajeInfo">
        <p>NSS: <strong><%= nssConsultado %></strong></p>
        <% if (totalMeses != null) { %>
        <p>Total cotizado: <strong><%= totalMeses %> meses</strong>
           (<%= totalMeses / 12 %> a&ntilde;os y <%= totalMeses % 12 %> meses)</p>
        <% } %>
    </div>
    <% } %>

    <logic:messagesPresent>
        <div class="mensajeError"><html:errors/></div>
    </logic:messagesPresent>

    <%
        List cotizaciones = (List) request.getAttribute("historialCotizaciones");
    %>

    <% if (cotizaciones == null || cotizaciones.isEmpty()) { %>
    <div class="mensajeInfo">
        <p>No se encontraron cotizaciones registradas para este afiliado.</p>
    </div>
    <% } else { %>

    <table class="tablaListado" border="1" cellpadding="5" cellspacing="0" width="100%">
        <thead>
            <tr class="cabecera">
                <th>Empleador (CCC)</th>
                <th>Periodo Desde</th>
                <th>Periodo Hasta</th>
                <th>Base CC</th>
                <th>Base CP</th>
                <th>Grupo Tarifa</th>
                <th>R&eacute;gimen</th>
                <th>Jornada Parcial</th>
            </tr>
        </thead>
        <tbody>
        <%
            for (int i = 0; i < cotizaciones.size(); i++) {
                Cotizacion c = (Cotizacion) cotizaciones.get(i);
        %>
        <tr class="<%= i % 2 == 0 ? "filaImpar" : "filaPar" %>">
            <td><code><%= c.getCccEmpleador() %></code></td>
            <td>
                <%
                    if (c.getPeriodoDesde() != null) {
                        out.print(new java.text.SimpleDateFormat("MM/yyyy").format(c.getPeriodoDesde()));
                    }
                %>
            </td>
            <td>
                <%
                    if (c.getPeriodoHasta() != null) {
                        out.print(new java.text.SimpleDateFormat("MM/yyyy").format(c.getPeriodoHasta()));
                    }
                %>
            </td>
            <td>
                <%= c.getBaseContingenciasComunes() != null ?
                    ImporteUtil.formatearEuros(c.getBaseContingenciasComunes()) + " &euro;" : "-" %>
            </td>
            <td>
                <%= c.getBaseContingenciasProfesionales() != null ?
                    ImporteUtil.formatearEuros(c.getBaseContingenciasProfesionales()) + " &euro;" : "-" %>
            </td>
            <td><%= c.getGrupoTarifa() != null ? c.getGrupoTarifa() : "-" %></td>
            <td><%= c.getRegimen() %></td>
            <td><%= c.isJornadaParcial() ? "S&iacute; (" + c.getPorcentajeJornada() + "%)" : "No" %></td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>

    <div class="botones">
        <a href="javascript:history.back()">
            <input type="button" value="Volver" class="botonSecundario"/>
        </a>
    </div>

</div>

<%@ include file="../common/footer.jsp" %>

</body>
</html>
