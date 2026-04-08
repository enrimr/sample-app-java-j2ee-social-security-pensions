<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib uri="http://struts.apache.org/tags-html"  prefix="html"%>
<%@ taglib uri="http://struts.apache.org/tags-bean"  prefix="bean"%>
<%@ taglib uri="http://struts.apache.org/tags-logic" prefix="logic"%>
<%@ page import="com.segsocial.giss.seguridad.model.Usuario"%>
<%@ page import="com.segsocial.giss.common.util.Constants"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<%
    Usuario usuarioSesion = (Usuario) session.getAttribute(Constants.SESION_USUARIO);
    if (usuarioSesion == null) {
        response.sendRedirect(request.getContextPath() + "/seguridad/login.do");
        return;
    }
    String rol = usuarioSesion.getRol();
    boolean esAdmin      = Constants.ROL_ADMIN.equals(rol);
    boolean esSupervisor = Constants.ROL_SUPERVISOR.equals(rol) || esAdmin;
%>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <title>GISS - Menu Principal</title>
    <link rel="stylesheet" type="text/css" href="<%=request.getContextPath()%>/css/giss.css">
</head>
<body>

<!-- Cabecera principal -->
<div id="header">
    <table width="100%" cellpadding="5" cellspacing="0">
        <tr>
            <td width="200">
                <img src="<%=request.getContextPath()%>/images/logo_ss.gif"
                     alt="Seguridad Social" width="120" height="50"/>
            </td>
            <td>
                <span class="tituloApp">GISS - Gesti&oacute;n Integral de la Seguridad Social</span>
            </td>
            <td align="right">
                <span class="infoUsuario">
                    <strong><%=usuarioSesion.getNombreCompleto()%></strong>
                    | Rol: <%=usuarioSesion.getRol()%>
                    | <%=usuarioSesion.getDependencia() != null ? usuarioSesion.getDependencia() : "Sin dependencia"%>
                </span><br/>
                <a href="<%=request.getContextPath()%>/seguridad/logout.do" class="enlaceCerrar">
                    Cerrar sesi&oacute;n
                </a>
            </td>
        </tr>
    </table>
</div><!-- header -->

<div id="contenedor">

    <!-- Menu lateral izquierdo -->
    <div id="menuLateral">

        <div class="menuSeccion">
            <span class="menuTitulo">&#9658; Afiliados</span>
            <ul class="menuItems">
                <li><a href="<%=request.getContextPath()%>/afiliados/alta.do">Alta de Afiliado</a></li>
                <li><a href="<%=request.getContextPath()%>/afiliados/baja.do">Baja de Afiliado</a></li>
                <li><a href="<%=request.getContextPath()%>/afiliados/modificacion.do">Modificaci&oacute;n</a></li>
                <li><a href="<%=request.getContextPath()%>/afiliados/consulta.do">Consulta</a></li>
            </ul>
        </div>

        <div class="menuSeccion">
            <span class="menuTitulo">&#9658; Pensiones</span>
            <ul class="menuItems">
                <li><a href="<%=request.getContextPath()%>/pensiones/solicitar.do">Solicitar Pensi&oacute;n</a></li>
                <li><a href="<%=request.getContextPath()%>/pensiones/consulta.do">Consulta de Pensiones</a></li>
                <% if (esSupervisor) { %>
                <li><a href="<%=request.getContextPath()%>/pensiones/resolucion.do">Resoluci&oacute;n</a></li>
                <% } %>
            </ul>
        </div>

        <div class="menuSeccion">
            <span class="menuTitulo">&#9658; Pagos</span>
            <ul class="menuItems">
                <li><a href="<%=request.getContextPath()%>/pagos/consulta.do">Consulta de Pagos</a></li>
                <li><a href="<%=request.getContextPath()%>/pagos/historial.do">Historial de Pagos</a></li>
            </ul>
        </div>

        <div class="menuSeccion">
            <span class="menuTitulo">&#9658; Cotizaciones</span>
            <ul class="menuItems">
                <li><a href="<%=request.getContextPath()%>/cotizaciones/consulta.do">Historial Laboral</a></li>
            </ul>
        </div>

        <div class="menuSeccion">
            <span class="menuTitulo">&#9658; Expedientes</span>
            <ul class="menuItems">
                <li><a href="<%=request.getContextPath()%>/expedientes/abrir.do">Abrir Expediente</a></li>
                <li><a href="<%=request.getContextPath()%>/expedientes/consulta.do">Consulta</a></li>
            </ul>
        </div>

        <div class="menuSeccion">
            <span class="menuTitulo">&#9658; Beneficiarios</span>
            <ul class="menuItems">
                <li><a href="<%=request.getContextPath()%>/beneficiarios/gestion.do">Gesti&oacute;n</a></li>
            </ul>
        </div>

        <% if (esSupervisor) { %>
        <div class="menuSeccion">
            <span class="menuTitulo">&#9658; Auditor&iacute;a</span>
            <ul class="menuItems">
                <li><a href="<%=request.getContextPath()%>/auditoria/consulta.do">Consulta de Auditoria</a></li>
            </ul>
        </div>
        <% } %>

        <% if (esAdmin) { %>
        <div class="menuSeccion">
            <span class="menuTitulo">&#9658; Procesos Batch</span>
            <ul class="menuItems">
                <li><a href="<%=request.getContextPath()%>/batch/control.do">Control de Jobs</a></li>
                <li><a href="<%=request.getContextPath()%>/batch/estado.do">Estado de Ejecuci&oacute;n</a></li>
            </ul>
        </div>
        <% } %>

    </div><!-- menuLateral -->

    <!-- Contenido principal -->
    <div id="contenidoPrincipal">
        <h2>Bienvenido/a, <%=usuarioSesion.getNombreCompleto()%></h2>
        <p>Seleccione una opci&oacute;n del menu para continuar.</p>

        <div class="resumenEstado">
            <h3>Estado del sistema</h3>
            <table class="tablaInfo" border="1" cellpadding="5">
                <tr>
                    <td>Servidor:</td>
                    <td><%=request.getServerName()%></td>
                </tr>
                <tr>
                    <td>Fecha y hora:</td>
                    <td><%= new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new java.util.Date()) %></td>
                </tr>
                <tr>
                    <td>Entorno:</td>
                    <td><strong>PRODUCCION</strong></td>
                </tr>
                <tr>
                    <td>Scheduler Batch:</td>
                    <td>
                        <span style="color: green;">&#9679; ACTIVO</span>
                    </td>
                </tr>
                <tr>
                    <td>Modo CICS:</td>
                    <td>MOCK (simulado)</td>
                </tr>
            </table>
        </div>

    </div><!-- contenidoPrincipal -->

</div><!-- contenedor -->

<div id="footer">
    <p>GISS v1.0.0 | Ministerio de Trabajo y Asuntos Sociales &copy; 2008 |
       <a href="#">Aviso legal</a> |
       <a href="#">Accesibilidad</a>
    </p>
</div>

</body>
</html>
