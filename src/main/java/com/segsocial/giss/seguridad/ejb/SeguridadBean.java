package com.segsocial.giss.seguridad.ejb;

import com.segsocial.giss.auditoria.model.AuditoriaRegistro;
import com.segsocial.giss.common.exception.SeguridadException;
import com.segsocial.giss.common.util.Constants;
import com.segsocial.giss.seguridad.dao.UsuarioDAO;
import com.segsocial.giss.seguridad.model.Usuario;
import org.apache.log4j.Logger;

import javax.ejb.CreateException;
import javax.ejb.EJBException;
import javax.ejb.SessionBean;
import javax.ejb.SessionContext;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;

/**
 * Session Bean Stateless para la gestion de seguridad y autenticacion.
 *
 * Gestiona el proceso de autenticacion de funcionarios con:
 * - Verificacion de credenciales (login + password SHA-256)
 * - Control de intentos fallidos (bloqueo tras 3 fallos)
 * - Registro de auditoría de accesos
 * - Gestion de roles y permisos
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class SeguridadBean implements SessionBean {

    private static final Logger log = Logger.getLogger(SeguridadBean.class);

    private SessionContext sessionContext;
    private UsuarioDAO     usuarioDAO;

    /**
     * Autentica a un usuario del sistema.
     *
     * @param login    login del funcionario
     * @param password password en texto plano (se hashea internamente)
     * @return el objeto Usuario si la autenticacion es correcta
     * @throws SeguridadException si las credenciales son invalidas o la cuenta esta bloqueada
     */
    public Usuario autenticar(String login, String password) throws SeguridadException {
        log.info("Intento de autenticacion para login: " + login);

        if (login == null || login.trim().length() == 0) {
            throw new SeguridadException(SeguridadException.CREDENCIALES_INVALIDAS,
                "El login es obligatorio");
        }

        // Buscar usuario en BD
        Usuario usuario = usuarioDAO.buscarPorLogin(login.toLowerCase().trim());

        if (usuario == null) {
            log.warn("Intento de login con usuario inexistente: " + login);
            // No revelar si el usuario existe o no (seguridad)
            throw new SeguridadException(SeguridadException.CREDENCIALES_INVALIDAS,
                "Credenciales invalidas. Por favor, verifique su login y password.");
        }

        // Verificar que la cuenta esta activa
        if (!usuario.isActivo()) {
            log.warn("Intento de acceso a cuenta inactiva: " + login);
            throw new SeguridadException(SeguridadException.USUARIO_NO_ACTIVO,
                "Su cuenta esta desactivada. Contacte con el administrador del sistema.");
        }

        // Verificar que no esta bloqueada
        if (usuario.isBloqueado()) {
            log.warn("Intento de acceso a cuenta bloqueada: " + login);
            throw new SeguridadException(SeguridadException.CUENTA_BLOQUEADA,
                "Su cuenta ha sido bloqueada por exceso de intentos fallidos. " +
                "Contacte con el administrador del sistema.");
        }

        // Verificar password
        String hashPassword = calcularHashSHA256(password);
        if (!hashPassword.equals(usuario.getPasswordHash())) {
            // Incrementar contador de intentos fallidos
            int intentosFallidos = usuario.getIntentosFallidos() + 1;
            usuario.setIntentosFallidos(intentosFallidos);
            log.warn("Password incorrecto para usuario: " + login +
                     " - Intento " + intentosFallidos + " de " + Constants.MAX_INTENTOS_LOGIN);

            if (intentosFallidos >= Constants.MAX_INTENTOS_LOGIN) {
                usuario.setBloqueado(true);
                usuario.setFechaBloqueo(new Date());
                log.warn("Cuenta BLOQUEADA por exceso de intentos: " + login);
            }

            usuarioDAO.actualizar(usuario);

            throw new SeguridadException(SeguridadException.CREDENCIALES_INVALIDAS,
                "Credenciales invalidas. Intentos restantes: " +
                (Constants.MAX_INTENTOS_LOGIN - intentosFallidos));
        }

        // Autenticacion correcta - actualizar datos de acceso
        usuario.setIntentosFallidos(0);
        usuario.setFechaUltimoAcceso(new Date());
        usuarioDAO.actualizar(usuario);

        log.info("Autenticacion correcta para usuario: " + login + " - Rol: " + usuario.getRol());
        return usuario;
    }

    /**
     * Verifica si un usuario tiene permiso para acceder a un recurso.
     *
     * @param login    login del usuario
     * @param recurso  recurso a acceder (ej: "pensiones.aprobar", "batch.ejecutar")
     * @return true si tiene permiso
     */
    public boolean tienePermiso(String login, String recurso) {
        if (login == null || recurso == null) return false;

        Usuario usuario = usuarioDAO.buscarPorLogin(login);
        if (usuario == null || !usuario.isActivo()) return false;

        String rol = usuario.getRol();

        // ADMIN tiene acceso total
        if (Constants.ROL_ADMIN.equals(rol)) return true;

        // SUPERVISOR puede aprobar/denegar y ver batch
        if (Constants.ROL_SUPERVISOR.equals(rol)) {
            if (recurso.startsWith("pensiones.") || recurso.startsWith("auditoria.") ||
                recurso.startsWith("batch.consulta")) {
                return true;
            }
        }

        // FUNCIONARIO tiene acceso basico de lectura y tramitacion
        if (Constants.ROL_FUNCIONARIO.equals(rol)) {
            if (recurso.startsWith("afiliados.") || recurso.startsWith("cotizaciones.") ||
                recurso.startsWith("pensiones.consulta") || recurso.startsWith("pagos.consulta")) {
                return true;
            }
        }

        log.debug("Acceso denegado - Login: " + login + " - Rol: " + rol + " - Recurso: " + recurso);
        return false;
    }

    /**
     * Cambia el password de un usuario.
     */
    public void cambiarPassword(String login, String passwordActual, String passwordNuevo)
            throws SeguridadException {

        // Verificar password actual
        autenticar(login, passwordActual);

        Usuario usuario = usuarioDAO.buscarPorLogin(login);
        usuario.setPasswordHash(calcularHashSHA256(passwordNuevo));
        // Caducidad 90 dias
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.DAY_OF_YEAR, 90);
        usuario.setFechaCaducidadPassword(cal.getTime());

        usuarioDAO.actualizar(usuario);
        log.info("Password cambiado para usuario: " + login);
    }

    /**
     * Calcula el hash SHA-256 de un password en hexadecimal.
     */
    public static String calcularHashSHA256(String password) {
        if (password == null) return "";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes("UTF-8"));
            StringBuffer sb = new StringBuffer();
            for (int i = 0; i < hash.length; i++) {
                sb.append(String.format("%02x", hash[i]));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 no disponible", e);
        } catch (java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("UTF-8 no disponible", e);
        }
    }

    public void ejbCreate() throws CreateException {
        usuarioDAO = new UsuarioDAO();
    }

    public void ejbRemove() throws EJBException {}
    public void ejbActivate() throws EJBException {}
    public void ejbPassivate() throws EJBException {}

    public void setSessionContext(SessionContext ctx) throws EJBException {
        this.sessionContext = ctx;
    }
}
