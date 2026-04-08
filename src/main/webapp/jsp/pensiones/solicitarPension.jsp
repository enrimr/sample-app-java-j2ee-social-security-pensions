<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib uri="http://struts.apache.org/tags-html"  prefix="html"%>
<%@ taglib uri="http://struts.apache.org/tags-bean"  prefix="bean"%>
<%@ taglib uri="http://struts.apache.org/tags-logic" prefix="logic"%>
<%@ page import="java.math.BigDecimal"%>
<%@ page import="com.segsocial.giss.common.util.ImporteUtil"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <title>GISS - Solicitud de Pensi&oacute;n</title>
    <link rel="stylesheet" type="text/css" href="<%=request.getContextPath()%>/css/giss.css">
    <script type="text/javascript" src="<%=request.getContextPath()%>/js/giss.js"></script>
</head>
<body>

<%@ include file="../common/header.jsp" %>

<div id="contenidoPrincipal">

    <h2>Solicitud de Pensi&oacute;n de la Seguridad Social</h2>

    <!-- Vista previa del calculo (si viene de la pantalla de previsualizar) -->
    <% BigDecimal importeEstimado = (BigDecimal) request.getAttribute("importeEstimado"); %>
    <% if (importeEstimado != null) { %>
    <div class="mensajeInfo">
        <h3>Previsi&oacute;n de importe calculada</h3>
        <p>Seg&uacute;n los per&iacute;odos de cotizaci&oacute;n registrados, el importe mensual
        estimado de la pensi&oacute;n ser&iacute;a de:
        <strong><%= ImporteUtil.formatearEuros(importeEstimado) %></strong>
        (sujeto a revisi&oacute;n por el funcionario resolutor).</p>
        <p><em>Nota: Este importe es orientativo y puede variar seg&uacute;n la documentaci&oacute;n
        aportada al expediente.</em></p>
    </div>
    <% } %>

    <!-- Errores -->
    <logic:messagesPresent>
        <div class="mensajeError">
            <html:errors/>
        </div>
    </logic:messagesPresent>

    <html:form action="/pensiones/solicitar" method="post" styleClass="formGiss">

        <fieldset>
            <legend>Datos del Solicitante</legend>
            <table cellpadding="5" cellspacing="0" border="0" class="formTable">
                <tr>
                    <td class="labelCell">
                        <label for="nss"><span class="obligatorio">*</span>
                        N&uacute;mero de Seguridad Social (NSS):</label>
                    </td>
                    <td class="inputCell">
                        <html:text property="nss" styleId="nss" size="14" maxlength="12"
                                   styleClass="inputText" onblur="validarNSS(this)"/>
                        <span class="ayuda">(12 d&iacute;gitos)</span>
                    </td>
                </tr>
            </table>
        </fieldset>

        <fieldset>
            <legend>Tipo de Pensi&oacute;n Solicitada</legend>
            <table cellpadding="5" cellspacing="0" border="0" class="formTable">
                <tr>
                    <td class="labelCell">
                        <label for="tipoPension"><span class="obligatorio">*</span> Tipo de pensi&oacute;n:</label>
                    </td>
                    <td class="inputCell">
                        <html:select property="tipoPension" styleId="tipoPension" styleClass="selectGiss"
                                     onchange="mostrarCamposSegunTipo(this.value)">
                            <html:option value="">-- Seleccione el tipo de pensi&oacute;n --</html:option>
                            <html:option value="JUBILACION">Pensi&oacute;n de Jubilaci&oacute;n</html:option>
                            <html:option value="INVALIDEZ">Pensi&oacute;n de Invalidez / Incapacidad Permanente</html:option>
                            <html:option value="VIUDEDAD">Pensi&oacute;n de Viudedad</html:option>
                            <html:option value="ORFANDAD">Pensi&oacute;n de Orfandad</html:option>
                        </html:select>
                    </td>
                </tr>

                <!-- Campos adicionales para pension de Invalidez -->
                <tr id="filaGradoInvalidez" style="display:none;">
                    <td class="labelCell">
                        <label for="gradoIncapacidad">Grado de incapacidad (%):</label>
                    </td>
                    <td class="inputCell">
                        <html:select property="gradoIncapacidad" styleId="gradoIncapacidad" styleClass="selectGiss">
                            <html:option value="33">Incapacidad Permanente Parcial (33%)</html:option>
                            <html:option value="65">Incapacidad Permanente Total (65%)</html:option>
                            <html:option value="100">Incapacidad Permanente Absoluta / Gran Invalidez (100%)</html:option>
                        </html:select>
                    </td>
                </tr>

                <!-- Campos para viudedad y orfandad: NSS causante -->
                <tr id="filaNssCausante" style="display:none;">
                    <td class="labelCell">
                        <label for="nssCausante">NSS del causante (fallecido):</label>
                    </td>
                    <td class="inputCell">
                        <html:text property="nssCausante" styleId="nssCausante" size="14" maxlength="12"
                                   styleClass="inputText"/>
                        <span class="ayuda">(NSS del afiliado fallecido del que deriva la pensi&oacute;n)</span>
                    </td>
                </tr>

                <tr>
                    <td class="labelCell"><label for="motivoSolicitud">Motivo de la solicitud:</label></td>
                    <td class="inputCell">
                        <html:textarea property="motivoSolicitud" styleId="motivoSolicitud"
                                       rows="4" cols="60" styleClass="textArea"/>
                    </td>
                </tr>
            </table>
        </fieldset>

        <div class="botones">
            <!-- Boton para previsualizar calculo antes de confirmar -->
            <html:submit property="accion" value="calcular" styleClass="botonSecundario">
                Calcular importe estimado
            </html:submit>
            &nbsp;&nbsp;
            <html:submit property="accion" value="solicitar" styleClass="botonPrincipal">
                Presentar Solicitud
            </html:submit>
            &nbsp;&nbsp;
            <html:button property="volver" styleClass="botonSecundario" onclick="history.back()">
                Cancelar
            </html:button>
        </div>

    </html:form>

    <!-- Informacion sobre tipos de pension -->
    <div class="informacion">
        <h4>Informaci&oacute;n sobre requisitos:</h4>
        <dl>
            <dt><strong>Jubilaci&oacute;n:</strong></dt>
            <dd>Edad m&iacute;nima: 65 a&ntilde;os. Per&iacute;odo m&iacute;nimo cotizado: 15 a&ntilde;os.</dd>
            <dt><strong>Invalidez:</strong></dt>
            <dd>Per&iacute;odo m&iacute;nimo cotizado: 5 a&ntilde;os. Requiere dictamen m&eacute;dico.</dd>
            <dt><strong>Viudedad:</strong></dt>
            <dd>Derivada del fallecimiento del cónyuge afiliado. 52% de la base reguladora del causante.</dd>
            <dt><strong>Orfandad:</strong></dt>
            <dd>Para hijos menores de 18 a&ntilde;os (o 22 si cursan estudios) del causante fallecido.</dd>
        </dl>
    </div>

</div>

<%@ include file="../common/footer.jsp" %>

<script type="text/javascript">
function mostrarCamposSegunTipo(tipo) {
    document.getElementById('filaGradoInvalidez').style.display = 'none';
    document.getElementById('filaNssCausante').style.display = 'none';

    if (tipo == 'INVALIDEZ') {
        document.getElementById('filaGradoInvalidez').style.display = '';
    } else if (tipo == 'VIUDEDAD' || tipo == 'ORFANDAD') {
        document.getElementById('filaNssCausante').style.display = '';
    }
}
</script>

</body>
</html>
