package com.segsocial.giss.afiliados.ejb;

import com.segsocial.giss.afiliados.dao.AfiliadoDAO;
import com.segsocial.giss.afiliados.model.Afiliado;
import com.segsocial.giss.common.exception.AfiliadoNoEncontradoException;
import com.segsocial.giss.common.exception.GissException;
import com.segsocial.giss.common.util.Constants;
import com.segsocial.giss.common.util.NssValidator;
import org.apache.log4j.Logger;

import javax.ejb.CreateException;
import javax.ejb.EJBException;
import javax.ejb.SessionBean;
import javax.ejb.SessionContext;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Session Bean Stateless para la gestion de Afiliados.
 *
 * Implementa las operaciones de alta, baja y modificacion de afiliados
 * en el sistema de Seguridad Social. Coordina las operaciones de negocio
 * con el DAO de afiliados y gestiona la logica de asignacion de NSS.
 *
 * La generacion del NSS sigue el formato oficial espanol:
 * PP (provincia) + CC (control) + NNNNNNN (numero de orden)
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class AfiliadoBean implements SessionBean {

    private static final Logger log = Logger.getLogger(AfiliadoBean.class);

    private SessionContext sessionContext;
    private AfiliadoDAO    afiliadoDAO;

    // =========================================================================
    // METODOS DE NEGOCIO
    // =========================================================================

    /**
     * Registra el alta de un nuevo afiliado.
     * Verifica que el NIF no este ya registrado y genera el NSS.
     */
    public String darAlta(Afiliado afiliado) throws GissException {
        log.info("Iniciando alta de afiliado con NIF: " + afiliado.getNif());

        // Validar que no existe ya un afiliado con ese NIF
        try {
            Afiliado existente = afiliadoDAO.buscarPorNif(afiliado.getNif());
            if (existente != null) {
                log.warn("Intento de alta duplicada para NIF: " + afiliado.getNif());
                throw new GissException("ERR_AFILIADO_002",
                    "Ya existe un afiliado con NIF: " + afiliado.getNif() +
                    " - NSS: " + existente.getNss());
            }
        } catch (AfiliadoNoEncontradoException e) {
            // Correcto: el NIF no existe, podemos continuar con el alta
            log.debug("NIF no encontrado, procediendo con alta: " + afiliado.getNif());
        }

        // Generar NSS basado en provincia y numero secuencial
        String nss = generarNss(afiliado.getProvinciaPadron(), afiliado.getRegimen());
        afiliado.setNss(nss);
        afiliado.setEstado(Constants.ESTADO_AFILIADO_ALTA);
        afiliado.setFechaAlta(new Date());
        afiliado.setUsuarioCreacion(sessionContext.getCallerPrincipal().getName());

        afiliadoDAO.guardar(afiliado);

        log.info("Alta de afiliado completada. NSS asignado: " + nss);
        return nss;
    }

    /**
     * Procesa la baja de un afiliado existente.
     */
    public void darBaja(String nss, Date fechaBaja, String causa)
            throws AfiliadoNoEncontradoException, GissException {

        log.info("Procesando baja de afiliado NSS: " + nss + ", causa: " + causa);

        Afiliado afiliado = afiliadoDAO.buscarPorNss(nss);

        if (!afiliado.isEnAlta()) {
            throw new GissException("ERR_AFILIADO_003",
                "El afiliado con NSS " + nss + " ya se encuentra de baja (estado: " + afiliado.getEstado() + ")");
        }

        // Determinar el tipo de baja
        if ("DEFUNCION".equals(causa)) {
            afiliado.setEstado(Constants.ESTADO_AFILIADO_BAJA_DEFUNCION);
        } else {
            afiliado.setEstado(Constants.ESTADO_AFILIADO_BAJA);
        }

        afiliado.setFechaBaja(fechaBaja != null ? fechaBaja : new Date());
        afiliado.setCausaBaja(causa);
        afiliado.setFechaModificacion(new Date());
        afiliado.setUsuarioModificacion(sessionContext.getCallerPrincipal().getName());

        afiliadoDAO.actualizar(afiliado);

        log.info("Baja de afiliado completada. NSS: " + nss);
    }

    /**
     * Actualiza los datos de un afiliado.
     */
    public void modificar(Afiliado afiliado)
            throws AfiliadoNoEncontradoException, GissException {

        log.info("Modificando datos de afiliado NSS: " + afiliado.getNss());

        // Verificar existencia
        Afiliado existente = afiliadoDAO.buscarPorNss(afiliado.getNss());

        // Actualizar solo los campos modificables (NSS y fechaAlta no cambian)
        existente.setNif(afiliado.getNif());
        existente.setNombre(afiliado.getNombre());
        existente.setApellido1(afiliado.getApellido1());
        existente.setApellido2(afiliado.getApellido2());
        existente.setDomicilio(afiliado.getDomicilio());
        existente.setMunicipioPadron(afiliado.getMunicipioPadron());
        existente.setProvinciaPadron(afiliado.getProvinciaPadron());
        existente.setCodigoPostalPadron(afiliado.getCodigoPostalPadron());
        existente.setEmail(afiliado.getEmail());
        existente.setTelefonoFijo(afiliado.getTelefonoFijo());
        existente.setTelefonoMovil(afiliado.getTelefonoMovil());
        existente.setEstadoCivil(afiliado.getEstadoCivil());
        existente.setFechaModificacion(new Date());
        existente.setUsuarioModificacion(sessionContext.getCallerPrincipal().getName());

        afiliadoDAO.actualizar(existente);

        log.info("Modificacion de afiliado completada. NSS: " + afiliado.getNss());
    }

    /**
     * Consulta un afiliado por su NSS.
     */
    public Afiliado consultarPorNss(String nss) throws AfiliadoNoEncontradoException {
        log.debug("Consultando afiliado por NSS: " + nss);

        if (!NssValidator.esValido(nss)) {
            log.warn("NSS con formato invalido: " + nss);
            throw new AfiliadoNoEncontradoException("ERR_AFILIADO_004",
                "El formato del NSS es invalido: " + nss);
        }

        return afiliadoDAO.buscarPorNss(nss);
    }

    /**
     * Busca un afiliado por su NIF.
     */
    public Afiliado buscarPorNif(String nif) throws AfiliadoNoEncontradoException {
        log.debug("Buscando afiliado por NIF: " + nif);
        return afiliadoDAO.buscarPorNif(nif);
    }

    /**
     * Busca afiliados por municipio de padron.
     */
    public List buscarPorMunicipio(String municipio) {
        log.debug("Buscando afiliados en municipio: " + municipio);
        return afiliadoDAO.buscarPorMunicipio(municipio);
    }

    /**
     * Cuenta el total de afiliados activos.
     */
    public long contarAfiliadosActivos() {
        return afiliadoDAO.contarPorEstado(Constants.ESTADO_AFILIADO_ALTA);
    }

    /**
     * Actualiza el IBAN del afiliado para domiciliacion de prestaciones.
     */
    public void actualizarCuentaBancaria(String nss, String iban)
            throws AfiliadoNoEncontradoException, GissException {

        log.info("Actualizando IBAN para afiliado NSS: " + nss);

        // Validar formato IBAN espanol (ES + 22 digitos)
        if (iban == null || !iban.matches("ES\\d{22}")) {
            throw new GissException("ERR_AFILIADO_005",
                "El formato del IBAN no es valido. Debe ser: ES seguido de 22 digitos");
        }

        Afiliado afiliado = afiliadoDAO.buscarPorNss(nss);
        afiliado.setIban(iban);
        afiliado.setFechaModificacion(new Date());
        afiliadoDAO.actualizar(afiliado);

        log.info("IBAN actualizado para NSS: " + nss);
    }

    // =========================================================================
    // METODOS PRIVADOS
    // =========================================================================

    /**
     * Genera un nuevo NSS basado en la provincia y regimen.
     * Formato: PP + 02 + NNNNNNN (secuencial)
     * En produccion se usaria una secuencia Oracle dedicada por provincia.
     */
    private String generarNss(String provincia, String regimen) {
        // Obtener codigo de provincia (2 digitos)
        String codigoProvincia = obtenerCodigoProvincia(provincia);

        // Generar numero secuencial (en produccion: SELECT SEQ_NSS_PP.NEXTVAL FROM DUAL)
        long secuencial = System.currentTimeMillis() % 9999999L;
        String numeroOrden = String.format("%07d", secuencial);

        // Calcular digito de control
        String nssBase = codigoProvincia + "02" + numeroOrden;
        long modulo = Long.parseLong(nssBase) % 97;
        String digitoControl = String.format("%02d", modulo);

        return codigoProvincia + "02" + numeroOrden + digitoControl;
    }

    private String obtenerCodigoProvincia(String provincia) {
        if (provincia == null || provincia.trim().length() == 0) return "28"; // Madrid por defecto
        // Simplificado - en produccion habria un catalogo completo
        if ("MADRID".equalsIgnoreCase(provincia))      return "28";
        if ("BARCELONA".equalsIgnoreCase(provincia))   return "08";
        if ("VALENCIA".equalsIgnoreCase(provincia))    return "46";
        if ("SEVILLA".equalsIgnoreCase(provincia))     return "41";
        if ("BILBAO".equalsIgnoreCase(provincia))      return "48";
        return "28"; // Por defecto Madrid
    }

    // =========================================================================
    // METODOS DEL CICLO DE VIDA EJB
    // =========================================================================

    public void ejbCreate() throws CreateException {
        log.debug("AfiliadoBean.ejbCreate() invocado");
        afiliadoDAO = new AfiliadoDAO();
    }

    public void ejbRemove() throws EJBException {
        log.debug("AfiliadoBean.ejbRemove() invocado");
    }

    public void ejbActivate() throws EJBException {
        // No aplica para Stateless Session Bean
    }

    public void ejbPassivate() throws EJBException {
        // No aplica para Stateless Session Bean
    }

    public void setSessionContext(SessionContext ctx) throws EJBException {
        this.sessionContext = ctx;
    }
}
