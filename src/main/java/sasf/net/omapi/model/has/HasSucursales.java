package sasf.net.omapi.model.has;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import sasf.net.omapi.utils.EntidadCamposGeneralesNew;

import java.util.Date;


/**
 * The persistent class for the age_seguros database table.
 * 
 */
@Cacheable(false)
@Entity
@Table(name="has_sucursales")
@NamedQuery(name="HasSucursales.findAll", query="SELECT a FROM HasSeguros a")
public class HasSucursales extends EntidadCamposGeneralesNew implements Serializable {
	private static final long serialVersionUID = 1L;

	public interface SucursalCreation {
	}

	public interface SucursalUpdate {
	}
	
	@Id
	private Integer id;

	@Valid
	@NotNull(groups = {SucursalCreation.class, SucursalUpdate.class}, message = "El código omni de la sucursal no puede ser nulo")
	@Column(name="codigo_omni")
	private String codigoOmni;

	@Valid
	@NotNull(groups = {SucursalCreation.class, SucursalUpdate.class}, message = "El nombre de la sucursal no puede ser nulo")
	@Column(name="nombre")
	private String nombre;


	@Valid
	@NotNull(groups = {SucursalCreation.class, SucursalUpdate.class}, message = "El email de la sucursal no puede ser nulo")
	@Column(name="email")
	private String email;

	@Valid
	@NotNull(groups = {SucursalCreation.class, SucursalUpdate.class}, message = "El emailBody de la sucursal no puede ser nulo")
	@Column(name="email_body")
	private String emailBody;

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getEmailBody() {
		return emailBody;
	}

	public void setEmailBody(String emailBody) {
		this.emailBody = emailBody;
	}

	@PrePersist
	void preInsert() {
		this.fechaIngreso = new Date();
	}
	
	@PreUpdate
	void preUpdate() {
		this.fechaModificacion = new Date();
	}

	public HasSucursales() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getCodigoOmni() {
		return this.codigoOmni;
	}

	public void setCodigoOmni(String codigoOmni) {
		this.codigoOmni = codigoOmni;
	}

	public String getNombre() {
		return this.nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getEstado() {
		return this.estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public Date getFechaIngreso() {
		return this.fechaIngreso;
	}

	public void setFechaIngreso(Date fechaIngreso) {
		this.fechaIngreso = fechaIngreso;
	}

	public Date getFechaModificacion() {
		return this.fechaModificacion;
	}

	public void setFechaModificacion(Date fechaModificacion) {
		this.fechaModificacion = fechaModificacion;
	}


	public Long getUsuarioIngreso() {
		return this.usuarioIngreso;
	}

	public void setUsuarioIngreso(Long usuarioIngreso) {
		this.usuarioIngreso = usuarioIngreso;
	}

	public Long getUsuarioModificacion() {
		return this.usuarioModificacion;
	}

	public void setUsuarioModificacion(Long usuarioModificacion) {
		this.usuarioModificacion = usuarioModificacion;
	}

}