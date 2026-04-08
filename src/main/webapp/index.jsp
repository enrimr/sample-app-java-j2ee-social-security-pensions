<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%--
  Página de entrada de la aplicación GISS.
  Redirige al login si no hay sesión activa.
--%>
<%
    // Redirigir inmediatamente al login
    response.sendRedirect(request.getContextPath() + "/seguridad/login.do");
%>
