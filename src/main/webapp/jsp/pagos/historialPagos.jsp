<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib uri="http://struts.apache.org/tags-html"  prefix="html"%>
<%@ taglib uri="http://struts.apache.org/tags-logic" prefix="logic"%>
<%@ page import="com.segsocial.giss.pagos.model.Pago"%>
<%@ page import="com.segsocial.giss.common.util.ImporteUtil"%>
<%@ page import="java.util.List"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <title>GISS - Historial de Pagos</title>
    <link rel="stylesheet" type="text/css" href="<%=request.getContextPath()%>/css/giss.css">
</head>
<body>

<%@ include file="../common/header.jsp" %>

<div id="contenidoPrincipal">

    <h2>Historial de Pagos de N&oacute;mina</h2>

    <%
        String nssConsultado = (String) request.getAttribute("nssConsultado");
    %>
    <% if (nssConsultado != null) { %>
    <p class="ayuda">NSS: <strong><%= nssConsultado %></strong></p>
    <% } %>

    <logic:messagesPresent>
        <div class="mensajeError"><html:errors/></div>
    </logic:messagesPresent>

    <%
        List pagos = (List) request.getAttribute("listaPagos");
    %>

    <% if (pagos == null || pagos.isEmpty()) { %>
    <div class="mensajeInfo">
        <p>No se encontraron pagos registrados.</p>
    </div>
    <% } else { %>

    <p>Total de pagos: <strong><%= pagos.size() %></strong></p>

    <table class="tablaListado" border="1" cellpadding="5" cellspacing="0" width="100%">
        <thead>
            <tr class="cabecera">
                <th>ID Pago</th>
                <th>Periodo N&oacute;mina</th>
                <th>Importe Bruto</th>
                <th>IRPF</th>
                <th>Importe Neto</th>
                <th>IBAN Destino</th>
                <th>Ref. CICS</th>
                <th>Estado</th>
                <th>Fecha Pago</th>
            </tr>
        </thead>
        <tbody>
        <%
            for (int i = 0; i < pagos.size(); i++) {
                Pago p = (Pago) pagos.get(i);
                String claseEstado = "PROCESADO".equals(p.getEstadoPago()) ? "estadoActivo" :
                                     "PENDIENTE".equals(p.getEstadoPago()) ? "estadoPausado" : "estadoError";
        %>
        <tr class="<%= i % 2 == 0 ? "filaImpar" : "filaPar" %>">
            <td><%= p.getId() %></td>
            <td><strong><%= p.getPeriodoNomina() %></strong></td>
            <td><%= p.getImporteBruto() != null ? ImporteUtil.formatearEuros(p.getImporteBruto()) : "-" %> &euro;</td>
            <td><%= p.getImporteIrpf() != null ? ImporteUtil.formatearEuros(p.getImporteIrpf()) : "-" %> &euro;</td>
            <td><strong><%= p.getImporteNeto() != null ? ImporteUtil.formatearEuros(p.getImporteNeto()) : "-" %> &euro;</strong></td>
            <td>
                <%
                    String iban = p.getIbanDestino();
                    if (iban != null && iban.length() > 8) {
                        // Mostrar IBAN enmascarado: ES12 **** **** **** **67 8901
                        out.print(iban.substring(0, 4) + " **** **** **** **"
                                + iban.substring(iban.length() - 6));
                    }
                %>
            </td>
            <td><code><%= p.getReferenciaCobol() != null ? p.getReferenciaCobol() : "-" %></code></td>
            <td class="<%= claseEstado %>"><%= p.getEstadoPago() %></td>
            <td>
                <%
                    if (p.getFechaPago() != null) {
                        out.print(new java.text.SimpleDateFormat("dd/MM/yyyy").format(p.getFechaPago()));
                    } else {
                        out.print("-");
                    }
                %>
            </td>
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
