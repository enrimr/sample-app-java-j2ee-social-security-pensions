package com.segsocial.giss.seguridad.filter;

import com.segsocial.giss.common.util.Constants;
import com.segsocial.giss.seguridad.model.Usuario;
import org.apache.log4j.Logger;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Filtro de seguridad para todas las peticiones HTTP de la aplicacion GISS.
 *
 * Verifica que el usuario esta autenticado en la sesion HTTP antes de
 * permitir el acceso a cualquier recurso protegido.
 *
 * Recursos no protegidos (URL patterns excluidos):
 * - /seguridad/login.do  -> pagina de login
 * - /css/*               -> hojas de estilo
 * - /js/*                -> javascript
 * - /images/*            -> imagenes
 *
 * Adicionalmente, verifica autorizacion basada en roles para URLs criticas:
 * - /batch/*             -> solo ROL_ADMIN
 * - /auditoria/*         -> ROL_SUPERVISOR o ROL_ADMIN
 * - /pensiones/resolucion* -> ROL_SUPERVISOR o ROL_ADMIN
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class SeguridadFilter implements Filter {

    private static final Logger log = Logger.getLogger(SeguridadFilter.class);

    private FilterConfig filterConfig;

    public void init(FilterConfig filterConfig) throws ServletException {
        this.filterConfig = filterConfig;
        log.info("SeguridadFilter inicializado");
    }

    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  httpRequest  = (HttpServletRequest)  request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String uri = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();

        // Eliminar context path para obtener la ruta relativa
        String rutaRelativa = uri.substring(contextPath.length());

        log.debug("SeguridadFilter - URI: " + rutaRelativa);

        // 1. Permitir acceso a recursos estaticos y login sin autenticacion
        if (esRecursoPublico(rutaRelativa)) {
            chain.doFilter(request, response);
            return;
        }

        // 2. Verificar sesion autenticada
        HttpSession sesion = httpRequest.getSession(false);
        Usuario usuario = (sesion != null) ?
            (Usuario) sesion.getAttribute(Constants.SESION_USUARIO) : null;

        if (usuario == null) {
            log.debug("Acceso no autenticado a: " + rutaRelativa + " - Redirigiendo a login");
            // Guardar URL original para redirigir despues del login
            if (sesion == null) sesion = httpRequest.getSession(true);
            sesion.setAttribute("urlOriginal", rutaRelativa);
            httpResponse.sendRedirect(contextPath + "/seguridad/login.do");
            return;
        }

        // 3. Verificar autorizacion basada en rol para URLs criticas
        if (!tieneAutorizacion(usuario, rutaRelativa)) {
            log.warn("Acceso denegado - Usuario: " + usuario.getLogin() +
                     " - Rol: " + usuario.getRol() + " - URL: " + rutaRelativa);
            httpRequest.setAttribute("mensajeError",
                "No tiene permisos para acceder a este recurso. " +
                "Recurso: " + rutaRelativa + " - Rol requerido: SUPERVISOR o ADMIN");
            httpRequest.getRequestDispatcher("/jsp/seguridad/accesoDenegado.jsp")
                       .forward(request, response);
            return;
        }

        // 4. Actualizar timestamp de ultima actividad
        sesion.setAttribute(Constants.SESION_ULTIMO_ACCESO, new java.util.Date());

        // 5. Continuar con la cadena de filtros
        chain.doFilter(request, response);
    }

    /**
     * Verifica si la URL es un recurso publico que no requiere autenticacion.
     */
    private boolean esRecursoPublico(String uri) {
        if (uri == null) return false;

        return uri.equals("/")                           ||
               uri.startsWith("/seguridad/login")       ||
               uri.startsWith("/seguridad/logout")      ||
               uri.startsWith("/css/")                  ||
               uri.startsWith("/js/")                   ||
               uri.startsWith("/images/")               ||
               uri.equals("/index.jsp")                 ||
               uri.startsWith("/error");
    }

    /**
     * Verifica si el usuario tiene autorizacion para acceder a la URL indicada.
     * Implementa control de acceso basado en roles (RBAC).
     */
    private boolean tieneAutorizacion(Usuario usuario, String uri) {
        if (usuario == null) return false;

        String rol = usuario.getRol();

        // ADMIN tiene acceso total
        if (Constants.ROL_ADMIN.equals(rol)) return true;

        // URLs restringidas a ADMIN
        if (uri.startsWith("/batch/")) {
            log.debug("URL restringida a ADMIN: " + uri + " - Rol actual: " + rol);
            return Constants.ROL_ADMIN.equals(rol);
        }

        // URLs restringidas a SUPERVISOR o ADMIN
        if (uri.startsWith("/auditoria/") ||
            uri.contains("/resolucion") ||
            uri.contains("/aprobar") ||
            uri.contains("/denegar")) {
            return Constants.ROL_SUPERVISOR.equals(rol) || Constants.ROL_ADMIN.equals(rol);
        }

        // El resto es accesible a cualquier usuario autenticado (FUNCIONARIO+)
        return true;
    }

    public void destroy() {
        log.info("SeguridadFilter destruido");
    }
}
