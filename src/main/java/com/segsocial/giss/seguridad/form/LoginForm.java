package com.segsocial.giss.seguridad.form;

import org.apache.struts.action.ActionErrors;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionMessage;

import javax.servlet.http.HttpServletRequest;

/**
 * ActionForm para el formulario de login.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class LoginForm extends ActionForm {

    private static final long serialVersionUID = 1L;

    private String login;
    private String password;

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public ActionErrors validate(ActionMapping mapping, HttpServletRequest request) {
        ActionErrors errors = new ActionErrors();

        if (login == null || login.trim().length() == 0) {
            errors.add("login", new ActionMessage("error.login.requerido"));
        }

        if (password == null || password.length() == 0) {
            errors.add("password", new ActionMessage("error.password.requerido"));
        }

        return errors;
    }

    public void reset(ActionMapping mapping, HttpServletRequest request) {
        this.password = null; // Limpiar password en reset por seguridad
    }
}
