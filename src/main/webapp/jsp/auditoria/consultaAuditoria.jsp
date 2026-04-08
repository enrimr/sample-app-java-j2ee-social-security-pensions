<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib uri="http://struts.apache.org/tags-html"  prefix="html"%>
<%@ taglib uri="http://struts.apache.org/tags-logic" prefix="logic"%>
<%@ page import="com.segsocial.giss.auditoria.model.AuditoriaRegistro"%>
<%@ page import="com.segsocial.giss.seguridad.model.Usuario"%>
<%@ page import="com.segsocial.giss.common.util.Constants"%>
<%@ page import="java.util.List"%>
<%-- Solo accesible para ROL_SUPERVISOR y ROL_ADMIN --%>
<%
    Usuario usuarioAuditoria = (Usuario) session.getAttribute(Constants.SESION_USUARIO);
    if (usuarioAuditoria == null
            || (!Constants.ROL_SUPERVISOR.equals(usuarioAuditoria.getRol())
                && !Constants.ROL_ADMIN.equals(usuarioAuditoria.getRol()))) {
        response.sendRedirect(request.getContextPath() + "/jsp/seguridad/accesoDenegado.jsp");
        return;
    }
%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <title>GISS - Consulta de Auditor&iacute;a</title>
    <link rel="stylesheet" type="text/css" href="<%=request.getContextPath()%>/css/giss.css">
</head>
<body>

<%@ include file="../common/header.jsp" %>

<div id="contenidoPrincipal">

    <h2>Registro de Auditor&iacute;a</h2>

    <!-- Filtros de búsqueda -->
    <html:form action="/auditoria/consulta" method="get" styleClass="formGiss">
        <fieldset>
            <legend>Filtros de B&uacute;squeda</legend>
            <table cellpadding="5" cellspacing="0" border="0" class="formTable">
                <tr>
                    <td class="labelCell"><label>Desde:</label></td>
                    <td class="inputCell">
                        <input type="text" name="fechaDesde" size="10" maxlength="10"
                               class="inputText"
                               value="<%=request.getParameter("fechaDesde") != null ? request.getParameter("fechaDesde") : ""%>"/>
                        <span class="ayuda">dd/MM/yyyy</span>
                    </td>
                    <td class="labelCell"><label>Hasta:</label></td>
                    <td class="inputCell">
                        <input type="text" name="fechaHasta" size="10" maxlength="10"
                               class="inputText"
                               value="<%=request.getParameter("fechaHasta") != null ? request.getParameter("fechaHasta") : ""%>"/>
                        <span class="ayuda">dd/MM/yyyy</span>
                    </td>
                </tr>
                <tr>
                    <td class="labelCell"><label>Usuario:</label></td>
                    <td class="inputCell">
                        <input type="text" name="login" size="20" maxlength="50"
                               class="inputText"
                               value="<%=request.getParameter("login") != null ? request.getParameter("login") : ""%>"/>
                    </td>
                    <td class="labelCell"><label>Acci&oacute;n:</label></td>
                    <td class="inputCell">
                        <select name="accion" class="selectGiss">
                            <option value="">-- Todas --</option>
                            <option value="ALTA_AFILIADO">Alta Afiliado</option>
                            <option value="BAJA_AFILIADO">Baja Afiliado</option>
                            <option value="MODIFICACION_AFILIADO">Modificación Afiliado</option>
                            <option value="SOLICITUD_PENSION">Solicitud Pensión</option>
                            <option value="APROBACION_PENSION">Aprobación Pensión</option>
                            <option value="PAGO_NOMINA">Pago Nómina</option>
                            <option value="LOGIN_OK">Login Exitoso</option>
                            <option value="LOGIN_FALLIDO">Login Fallido</option>
                            <option value="BATCH_INICIO">Inicio Batch</option>
                            <option value="CONSULTA_CICS">Consulta CICS</option>
                        </select>
                    </td>
                </tr>
            </table>
        </fieldset>
        <div class="botones">
            <input type="submit" value="Filtrar" class="botonPrincipal"/>
            &nbsp;&nbsp;
            <input type="reset" value="Limpiar" class="botonSecundario"/>
        </div>
    </html:form>

    <%
        List registros = (List) request.getAttribute("registrosAuditoria");
        if (registros != null && !registros.isEmpty()) {
    %>
    <div class="seccion">
        <h3>Resultados: <%= registros.size() %> registros</h3>
        <table class="tablaListado" border="1" cellpadding="4" cellspacing="0" width="100%">
            <thead>
                <tr class="cabecera">
                    <th>Fecha/Hora</th>
                    <th>Usuario</th>
                    <th>Acci&oacute;n</th>
                    <th>NSS Afectado</th>
                    <th>Descripci&oacute;n</th>
                    <th>IP Origen</th>
                </tr>
            </thead>
            <tbody>
            <%
                java.text.SimpleDateFormat sdfAudit = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                for (int i = 0; i < registros.size(); i++) {
                    AuditoriaRegistro reg = (AuditoriaRegistro) registros.get(i);
                    boolean esLoginFallido = AuditoriaRegistro.ACCION_LOGIN_FALLIDO.equals(reg.getAccion());
            %>
            <tr class="<%= i % 2 == 0 ? "filaImpar" : "filaPar" %>"
                style="<%= esLoginFallido ? "background-color:#fff0f0;" : "" %>">
                <td>
                    <%= reg.getFechaAccion() != null ? sdfAudit.format(reg.getFechaAccion()) : "" %>
                </td>
                <td><strong><%= reg.getLogin() != null ? reg.getLogin() : "-" %></strong></td>
                <td><code><%= reg.getAccion() %></code></td>
                <td><%= reg.getNssAfectado() != null ? reg.getNssAfectado() : "-" %></td>
                <td><%= reg.getDescripcion() != null ? reg.getDescripcion() : "" %></td>
                <td><%= reg.getIpOrigen() != null ? reg.getIpOrigen() : "" %></td>
            </tr>
            <% } %>
            </tbody>
        </table>
    </div>
    <% } else if (registros != null) { %>
    <div class="mensajeInfo">
        <p>No se encontraron registros de auditor&iacute;a con los filtros indicados.</p>
    </div>
    <% } %>

</div>

<%@ include file="../common/footer.jsp" %>

</body>
</html>
