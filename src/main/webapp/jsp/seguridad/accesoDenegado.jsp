<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ page import="com.segsocial.giss.seguridad.model.Usuario"%>
<%@ page import="com.segsocial.giss.common.util.Constants"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <title>GISS - Acceso Denegado</title>
    <link rel="stylesheet" type="text/css" href="<%=request.getContextPath()%>/css/giss.css">
</head>
<body>

<%@ include file="./../../jsp/common/header.jsp" %>

<div id="contenidoPrincipal">
    <h2 style="color:#CC0000;">Acceso Denegado</h2>

    <div class="mensajeError">
        <p><strong>No tiene permisos suficientes para acceder a esta funcionalidad.</strong></p>
        <p>Su perfil de usuario no tiene autorizaci&oacute;n para realizar la operaci&oacute;n
           solicitada. Si cree que deber&iacute;a tener acceso, contacte con el administrador
           del sistema.</p>
    </div>

    <%
        Usuario usuarioActual = (Usuario) session.getAttribute(Constants.SESION_USUARIO);
        if (usuarioActual != null) {
    %>
    <div class="informacion">
        <p>Usuario: <strong><%= usuarioActual.getLogin() %></strong></p>
        <p>Rol asignado: <strong><%= usuarioActual.getRol() %></strong></p>
        <p>URL solicitada: <%= request.getAttribute("javax.servlet.forward.request_uri") %></p>
    </div>
    <% } %>

    <div class="botones">
        <a href="javascript:history.back()">
            <input type="button" value="Volver" class="botonSecundario"/>
        </a>
        &nbsp;&nbsp;
        <a href="<%=request.getContextPath()%>/index.jsp">
            <input type="button" value="Ir al inicio" class="botonPrincipal"/>
        </a>
    </div>
</div>

<%@ include file="./../../jsp/common/footer.jsp" %>

</body>
</html>
