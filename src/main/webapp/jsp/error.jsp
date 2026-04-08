<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"
         isErrorPage="true"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <title>GISS - Error del Sistema</title>
    <link rel="stylesheet" type="text/css" href="<%=request.getContextPath()%>/css/giss.css">
</head>
<body>

<div id="header">
    <span class="tituloApp">GISS - Gesti&oacute;n Integral de la Seguridad Social</span>
</div>

<div id="contenidoPrincipal" style="margin:20px;">
    <h2 style="color:#CC0000;">Error del Sistema</h2>

    <div class="mensajeError">
        <p><strong>Se ha producido un error inesperado en la aplicaci&oacute;n.</strong></p>
        <p>El incidente ha sido registrado autom&aacute;ticamente para su an&aacute;lisis
           por el equipo t&eacute;cnico.</p>
        <% if (exception != null) { %>
        <p>C&oacute;digo de error:
            <code><%= exception.getClass().getSimpleName() %></code></p>
        <% } %>
    </div>

    <div class="informacion">
        <p>Si el problema persiste, contacte con el soporte t&eacute;cnico indicando:</p>
        <ul>
            <li>Fecha y hora: <strong><%=new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new java.util.Date())%></strong></li>
            <li>La operaci&oacute;n que estaba realizando</li>
            <li>Su nombre de usuario</li>
        </ul>
        <p><strong>Tel&eacute;fono soporte:</strong> 900 100 200 (Extensi&oacute;n 4321)</p>
    </div>

    <div class="botones">
        <a href="<%=request.getContextPath()%>/index.jsp">
            <input type="button" value="Ir al inicio" class="botonPrincipal"/>
        </a>
    </div>
</div>

<div id="footer">
    &copy; 2008 Tesorería General de la Seguridad Social - GISS v1.0.0
</div>

</body>
</html>
