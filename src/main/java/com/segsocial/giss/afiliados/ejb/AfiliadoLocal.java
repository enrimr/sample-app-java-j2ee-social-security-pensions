package com.segsocial.giss.afiliados.ejb;

import com.segsocial.giss.afiliados.model.Afiliado;
import com.segsocial.giss.common.exception.AfiliadoNoEncontradoException;
import com.segsocial.giss.common.exception.GissException;

import javax.ejb.EJBLocalObject;
import java.util.Date;
import java.util.List;

/**
 * Interface local del EJB de gestion de afiliados.
 * Usada para llamadas intra-contenedor (misma JVM) sin overhead de serializacion.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface AfiliadoLocal extends EJBLocalObject {

    /**
     * Registra el alta de un nuevo afiliado en el sistema.
     * Asigna el NSS y graba en base de datos.
     *
     * @param afiliado datos del nuevo afiliado
     * @return NSS asignado
     * @throws GissException si el NIF ya existe o datos invalidos
     */
    String darAlta(Afiliado afiliado) throws GissException;

    /**
     * Procesa la baja de un afiliado.
     *
     * @param nss       NSS del afiliado
     * @param fechaBaja fecha efectiva de baja
     * @param causa     causa de la baja (VOLUNTARIA, DEFUNCION, JUBILACION)
     * @throws AfiliadoNoEncontradoException si el NSS no existe
     * @throws GissException si el afiliado ya esta de baja
     */
    void darBaja(String nss, Date fechaBaja, String causa)
            throws AfiliadoNoEncontradoException, GissException;

    /**
     * Actualiza los datos de un afiliado existente.
     *
     * @param afiliado datos actualizados (el NSS no puede cambiar)
     * @throws AfiliadoNoEncontradoException si el NSS no existe
     * @throws GissException si datos invalidos
     */
    void modificar(Afiliado afiliado)
            throws AfiliadoNoEncontradoException, GissException;

    /**
     * Busca un afiliado por su NSS.
     *
     * @param nss Numero de Seguridad Social
     * @return el afiliado encontrado
     * @throws AfiliadoNoEncontradoException si no existe
     */
    Afiliado consultarPorNss(String nss) throws AfiliadoNoEncontradoException;

    /**
     * Busca un afiliado por su NIF.
     *
     * @param nif NIF/NIE del ciudadano
     * @return el afiliado encontrado
     * @throws AfiliadoNoEncontradoException si no existe
     */
    Afiliado buscarPorNif(String nif) throws AfiliadoNoEncontradoException;

    /**
     * Busca afiliados por municipio de padron.
     *
     * @param municipio nombre del municipio
     * @return lista de afiliados en ese municipio
     */
    List buscarPorMunicipio(String municipio);

    /**
     * Devuelve el numero total de afiliados en estado ALTA.
     */
    long contarAfiliadosActivos();

    /**
     * Actualiza la cuenta bancaria (IBAN) del afiliado para domiciliacion de pagos.
     *
     * @param nss  NSS del afiliado
     * @param iban nuevo IBAN (formato ES00 0000 0000 00 0000000000)
     * @throws AfiliadoNoEncontradoException si NSS no existe
     * @throws GissException si IBAN invalido
     */
    void actualizarCuentaBancaria(String nss, String iban)
            throws AfiliadoNoEncontradoException, GissException;
}
