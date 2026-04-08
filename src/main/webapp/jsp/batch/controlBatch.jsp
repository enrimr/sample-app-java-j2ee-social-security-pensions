<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib uri="http://struts.apache.org/tags-html"  prefix="html"%>
<%@ taglib uri="http://struts.apache.org/tags-logic" prefix="logic"%>
<%@ page import="com.segsocial.giss.batch.scheduler.QuartzSchedulerManager"%>
<%@ page import="com.segsocial.giss.common.util.Constants"%>
<%@ page import="com.segsocial.giss.seguridad.model.Usuario"%>
<%-- Solo accesible para ROL_ADMIN --%>
<%
    Usuario usuarioSesion = (Usuario) session.getAttribute(Constants.SESION_USUARIO);
    if (usuarioSesion == null || !Constants.ROL_ADMIN.equals(usuarioSesion.getRol())) {
        response.sendRedirect(request.getContextPath() + "/jsp/seguridad/accesoDenegado.jsp");
        return;
    }

    // Procesar accion de control de jobs si se indica
    String accion   = request.getParameter("accion");
    String jobName  = request.getParameter("jobName");
    String mensajeAccion = null;

    if (accion != null && jobName != null) {
        try {
            if ("ejecutar".equals(accion)) {
                QuartzSchedulerManager.ejecutarAhora(jobName);
                mensajeAccion = "Job '" + jobName + "' enviado a ejecucion inmediata.";
            } else if ("pausar".equals(accion)) {
                QuartzSchedulerManager.pausarJob(jobName);
                mensajeAccion = "Job '" + jobName + "' pausado correctamente.";
            } else if ("reanudar".equals(accion)) {
                QuartzSchedulerManager.reanudarJob(jobName);
                mensajeAccion = "Job '" + jobName + "' reanudado correctamente.";
            }
        } catch (Exception e) {
            mensajeAccion = "ERROR al procesar accion '" + accion + "' en job '" + jobName + "': " + e.getMessage();
        }
    }
%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <meta http-equiv="Refresh" content="60"> <%-- Actualizar cada 60 segundos --%>
    <title>GISS - Control de Procesos Batch</title>
    <link rel="stylesheet" type="text/css" href="<%=request.getContextPath()%>/css/giss.css">
</head>
<body>

<%@ include file="../common/header.jsp" %>

<div id="contenidoPrincipal">

    <h2>Control de Procesos Batch</h2>
    <p class="ayuda">Esta pantalla se actualiza autom&aacute;ticamente cada 60 segundos.</p>

    <% if (mensajeAccion != null) { %>
    <div class="<%= mensajeAccion.startsWith("ERROR") ? "mensajeError" : "mensajeConfirmacion" %>">
        <p><%= mensajeAccion %></p>
    </div>
    <% } %>

    <table class="tablaListado" border="1" cellpadding="5" cellspacing="0" width="100%">
        <thead>
            <tr class="cabecera">
                <th>Job</th>
                <th>Descripci&oacute;n</th>
                <th>Expresi&oacute;n Cron</th>
                <th>Estado</th>
                <th>Acciones</th>
            </tr>
        </thead>
        <tbody>
            <%
                String[][] jobs = {
                    {Constants.JOB_NOMINA,           "N&oacute;mina mensual de pensiones",       "0 0 6 28 * ?"},
                    {Constants.JOB_REVALORIZACION,   "Revalorizaci&oacute;n anual IPC",           "0 0 0 1 1 ?"},
                    {Constants.JOB_NOTIFICACION_MASIVA, "Env&iacute;o masivo notificaciones",     "0 0 2 * * ?"},
                    {Constants.JOB_CONCILIACION,     "Conciliaci&oacute;n bancaria",              "0 0 8 * * ?"}
                };

                for (int i = 0; i < jobs.length; i++) {
                    String nombre     = jobs[i][0];
                    String descr      = jobs[i][1];
                    String cronExpr   = jobs[i][2];
                    String estado     = QuartzSchedulerManager.obtenerEstadoJob(nombre);
                    String claseEstado = estado.contains("ERROR") ? "estadoError" :
                                        "PAUSED".equals(estado) ? "estadoPausado" : "estadoActivo";
            %>
            <tr class="<%= i % 2 == 0 ? "filaImpar" : "filaPar" %>">
                <td><strong><%= nombre %></strong></td>
                <td><%= descr %></td>
                <td><code><%= cronExpr %></code></td>
                <td class="<%= claseEstado %>"><%= estado %></td>
                <td>
                    <form action="<%=request.getContextPath()%>/batch/control.do" method="post"
                          style="display:inline;">
                        <input type="hidden" name="jobName" value="<%= nombre %>"/>

                        <input type="submit" name="accion" value="ejecutar"
                               class="botonBatch botonEjecutar"
                               onclick="return confirm('¿Desea ejecutar el job <%= nombre %> ahora mismo?')"/>

                        <% if ("PAUSED".equals(estado)) { %>
                            <input type="submit" name="accion" value="reanudar"
                                   class="botonBatch botonReanudar"/>
                        <% } else { %>
                            <input type="submit" name="accion" value="pausar"
                                   class="botonBatch botonPausar"/>
                        <% } %>
                    </form>
                </td>
            </tr>
            <%  } %>
        </tbody>
    </table>

    <div class="seccion">
        <h3>Informaci&oacute;n del Scheduler</h3>
        <table class="tablaInfo" border="1" cellpadding="5">
            <tr>
                <td>Estado del Scheduler:</td>
                <td>
                    <% org.quartz.Scheduler sch = QuartzSchedulerManager.getScheduler(); %>
                    <% if (sch != null && sch.isStarted()) { %>
                        <span style="color:green;font-weight:bold;">&#9679; ACTIVO</span>
                    <% } else { %>
                        <span style="color:red;font-weight:bold;">&#9679; DETENIDO</span>
                    <% } %>
                </td>
            </tr>
            <tr>
                <td>Threads disponibles:</td>
                <td>5 (configurado en quartz.properties)</td>
            </tr>
            <tr>
                <td>Modo CICS:</td>
                <td>MOCK (los pagos se simulan sin conexi&oacute;n real al mainframe)</td>
            </tr>
            <tr>
                <td>Fecha/hora del servidor:</td>
                <td><%= new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new java.util.Date()) %></td>
            </tr>
        </table>
    </div>

</div>

<%@ include file="../common/footer.jsp" %>

</body>
</html>
