<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib uri="http://struts.apache.org/tags-html"  prefix="html"%>
<%@ taglib uri="http://struts.apache.org/tags-logic" prefix="logic"%>
<%@ page import="com.segsocial.giss.pensiones.model.Pension"%>
<%@ page import="com.segsocial.giss.common.util.ImporteUtil"%>
<%@ page import="java.util.List"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <title>GISS - Pensiones del Afiliado</title>
    <link rel="stylesheet" type="text/css" href="<%=request.getContextPath()%>/css/giss.css">
</head>
<body>

<%@ include file="../common/header.jsp" %>

<div id="contenidoPrincipal">

    <h2>Pensiones del Afiliado</h2>

    <%
        String nssConsultado = (String) request.getAttribute("nssConsultado");
        if (nssConsultado != null) {
    %>
    <p class="ayuda">NSS consultado: <strong><%= nssConsultado %></strong></p>
    <% } %>

    <!-- Errores -->
    <logic:messagesPresent>
        <div class="mensajeError">
            <html:errors/>
        </div>
    </logic:messagesPresent>

    <%
        List pensiones = (List) request.getAttribute("listaPensiones");
    %>

    <% if (pensiones == null || pensiones.isEmpty()) { %>
    <div class="mensajeInfo">
        <p>Este afiliado no tiene pensiones registradas.</p>
    </div>
    <% } else { %>

    <table class="tablaListado" border="1" cellpadding="5" cellspacing="0" width="100%">
        <thead>
            <tr class="cabecera">
                <th>ID Pensi&oacute;n</th>
                <th>Tipo</th>
                <th>Estado</th>
                <th>Importe Mensual</th>
                <th>Base Reguladora</th>
                <th>A&ntilde;os Cotizados</th>
                <th>Expediente</th>
                <th>Fecha Inicio</th>
                <th>Acciones</th>
            </tr>
        </thead>
        <tbody>
        <%
            for (int i = 0; i < pensiones.size(); i++) {
                Pension p = (Pension) pensiones.get(i);
                String claseFila = (i % 2 == 0) ? "filaImpar" : "filaPar";
                String claseEstado = "APROBADA".equals(p.getEstado()) ? "estadoActivo" :
                                     "EN_TRAMITE".equals(p.getEstado()) ? "estadoPausado" : "estadoError";
        %>
        <tr class="<%= claseFila %>">
            <td><strong><%= p.getId() %></strong></td>
            <td><%= p.getTipoPension() %></td>
            <td class="<%= claseEstado %>"><%= p.getEstado() %></td>
            <td><%= p.getImporteMensual() != null ? ImporteUtil.formatearEuros(p.getImporteMensual()) + " &euro;" : "-" %></td>
            <td><%= p.getBaseReguladora() != null ? ImporteUtil.formatearEuros(p.getBaseReguladora()) + " &euro;" : "-" %></td>
            <td><%= p.getAnyosCotizados() %></td>
            <td><%= p.getExpedienteId() != null ? p.getExpedienteId() : "-" %></td>
            <td>
                <%
                    if (p.getFechaInicio() != null) {
                        out.print(new java.text.SimpleDateFormat("dd/MM/yyyy").format(p.getFechaInicio()));
                    } else {
                        out.print("-");
                    }
                %>
            </td>
            <td>
                <% if ("EN_TRAMITE".equals(p.getEstado())) { %>
                <a href="<%=request.getContextPath()%>/pensiones/resolucion.do?expedienteId=<%= p.getExpedienteId() %>">[Resolver]</a>
                <% } %>
                <a href="<%=request.getContextPath()%>/pagos/historial.do?pensionId=<%= p.getId() %>">[Pagos]</a>
            </td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>

    <div class="botones">
        <a href="<%=request.getContextPath()%>/pensiones/solicitar.do?nss=<%= nssConsultado %>">
            <input type="button" value="Nueva solicitud de pensi&oacute;n" class="botonPrincipal"/>
        </a>
        &nbsp;&nbsp;
        <a href="javascript:history.back()">
            <input type="button" value="Volver" class="botonSecundario"/>
        </a>
    </div>

</div>

<%@ include file="../common/footer.jsp" %>

</body>
</html>
