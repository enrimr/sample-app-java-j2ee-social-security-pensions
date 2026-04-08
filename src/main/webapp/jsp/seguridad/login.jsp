<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib uri="http://struts.apache.org/tags-html"   prefix="html"%>
<%@ taglib uri="http://struts.apache.org/tags-bean"   prefix="bean"%>
<%@ taglib uri="http://struts.apache.org/tags-logic"  prefix="logic"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN"
    "http://www.w3.org/TR/html4/loose.dtd">
<html:html lang="es">
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <meta http-equiv="Cache-Control" content="no-cache, no-store, must-revalidate">
    <meta http-equiv="Pragma" content="no-cache">
    <meta http-equiv="Expires" content="0">
    <title>GISS - Identificacion de Usuario</title>
    <link rel="stylesheet" type="text/css" href="<%=request.getContextPath()%>/css/giss.css">
</head>
<body class="loginBody">

<div id="loginContainer">

    <div id="loginHeader">
        <img src="<%=request.getContextPath()%>/images/logo_ss.gif"
             alt="Seguridad Social" width="120" height="50"/>
        <h1>Gesti&oacute;n Integral de la Seguridad Social</h1>
        <h2>GISS v1.0</h2>
    </div>

    <div id="loginFormContainer">

        <h3>Identificaci&oacute;n de Usuario</h3>

        <!-- Mensajes de error -->
        <html:errors prefix="<div class='error'>" suffix="</div>"/>

        <html:form action="/seguridad/login" method="post">

            <table cellpadding="5" cellspacing="0" border="0" class="formTable">
                <tr>
                    <td class="labelCell">
                        <label for="login">Identificador de usuario:</label>
                    </td>
                    <td class="inputCell">
                        <html:text property="login" styleId="login" size="20" maxlength="50"
                                   styleClass="inputText" tabindex="1"/>
                    </td>
                </tr>
                <tr>
                    <td class="labelCell">
                        <label for="password">Contrase&ntilde;a:</label>
                    </td>
                    <td class="inputCell">
                        <html:password property="password" styleId="password" size="20" maxlength="50"
                                       styleClass="inputText" tabindex="2" redisplay="false"/>
                    </td>
                </tr>
                <tr>
                    <td colspan="2" align="center">
                        <html:submit styleClass="botonAcceder" tabindex="3">
                            Acceder al sistema
                        </html:submit>
                    </td>
                </tr>
            </table>

        </html:form>

        <div id="avisoSeguridad">
            <p><strong>Aviso:</strong> Este sistema es de uso exclusivo para funcionarios
            autorizados de la Seguridad Social. El acceso no autorizado est&aacute; prohibido
            y puede ser objeto de sanciones legales.</p>
        </div>

    </div><!-- loginFormContainer -->

    <div id="loginFooter">
        <p>Ministerio de Trabajo y Asuntos Sociales &copy; 2008</p>
        <p>Sistema GISS v1.0 | JBoss 4.2 | Java 5 | Struts 1.3</p>
    </div>

</div><!-- loginContainer -->

<script type="text/javascript">
    // Posicionar el cursor en el campo de login al cargar la pagina
    document.getElementById('login').focus();
</script>

</body>
</html:html>
