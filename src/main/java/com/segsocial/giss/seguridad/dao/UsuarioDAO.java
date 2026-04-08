package com.segsocial.giss.seguridad.dao;

import com.segsocial.giss.common.dao.BaseDAO;
import com.segsocial.giss.seguridad.model.Usuario;
import org.apache.log4j.Logger;
import org.hibernate.Session;
import java.util.List;

/**
 * DAO para la entidad Usuario.
 * Gestiona las credenciales y datos de acceso al sistema.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class UsuarioDAO extends BaseDAO {

    private static final Logger log = Logger.getLogger(UsuarioDAO.class);

    public void save(Usuario usuario) {
        getSession().save(usuario);
    }

    public void update(Usuario usuario) {
        getSession().update(usuario);
    }

    /**
     * Busca un usuario por su login.
     *
     * @param login Login del usuario
     * @return Usuario encontrado o null
     */
    public Usuario findByLogin(String login) {
        String hql = "FROM Usuario u WHERE u.login = :login";
        List resultados = ejecutarConsulta(hql, new Object[]{"login", login});
        return resultados.isEmpty() ? null : (Usuario) resultados.get(0);
    }

    /**
     * Obtiene todos los usuarios activos del sistema.
     *
     * @return Lista de usuarios activos
     */
    public List findActivos() {
        String hql = "FROM Usuario u WHERE u.activo = true ORDER BY u.login";
        return ejecutarConsulta(hql, new Object[]{});
    }

    /**
     * Obtiene usuarios por rol.
     *
     * @param rol Rol a filtrar
     * @return Lista de usuarios con ese rol
     */
    public List findByRol(String rol) {
        String hql = "FROM Usuario u WHERE u.rol = :rol AND u.activo = true";
        return ejecutarConsulta(hql, new Object[]{"rol", rol});
    }

    /**
     * Incrementa el contador de intentos fallidos de login.
     * Bloquea la cuenta si se superan MAX_INTENTOS.
     *
     * @param login Login del usuario
     * @return Número actual de intentos fallidos
     */
    public int incrementarIntentosFallidos(String login) {
        Usuario usuario = findByLogin(login);
        if (usuario != null) {
            int intentos = usuario.getIntentosFallidos() + 1;
            usuario.setIntentosFallidos(intentos);
            if (intentos >= 3) {
                usuario.setBloqueado(true);
                log.warn("Cuenta bloqueada por exceso de intentos fallidos: " + login);
            }
            getSession().update(usuario);
            return intentos;
        }
        return 0;
    }

    /**
     * Resetea el contador de intentos fallidos tras login exitoso.
     *
     * @param login Login del usuario
     */
    public void resetearIntentosFallidos(String login) {
        Usuario usuario = findByLogin(login);
        if (usuario != null) {
            usuario.setIntentosFallidos(0);
            getSession().update(usuario);
        }
    }
}
