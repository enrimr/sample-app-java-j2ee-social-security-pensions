<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ page import="com.segsocial.giss.seguridad.model.Usuario"%>
<%@ page import="com.segsocial.giss.common.util.Constants"%>
<%--
  Cabecera común incluida en todas las páginas de la aplicación GISS.
  Muestra el logo institucional, información del usuario y menú lateral.
--%>
<%
    Usuario usuarioCabecera = (Usuario) session.getAttribute(Constants.SESION_USUARIO);
    String loginCabecera = (usuarioCabecera != null) ? usuarioCabecera.getLogin() : "";
    String rolCabecera = (usuarioCabecera != null) ? usuarioCabecera.getRol() : "";
%>
<div id="header">
    <table width="100%" cellpadding="3" cellspacing="0" border="0">
        <tr>
            <td>
                <span class="tituloApp">
                    <img src="<%=request.getContextPath()%>/images/logo_ss.gif"
                         alt="Seguridad Social" height="30" border="0" style="vertical-align:middle"/>
                    &nbsp;GISS - Gesti&oacute;n Integral de la Seguridad Social
                </span>
            </td>
            <td align="right">
                <% if (usuarioCabecera != null) { %>
                <span class="infoUsuario">
                    Usuario: <strong><%= loginCabecera %></strong>
                    &nbsp;|&nbsp;
                    Rol: <%= rolCabecera %>
                    &nbsp;|&nbsp;
                    <a href="<%=request.getContextPath()%>/seguridad/logout.do"
                       class="enlaceCerrar">Cerrar sesi&oacute;n</a>
                </span>
                <% } %>
            </td>
        </tr>
    </table>
</div>

<div id="contenedor">
<%@ include file="menu.jsp" %>
