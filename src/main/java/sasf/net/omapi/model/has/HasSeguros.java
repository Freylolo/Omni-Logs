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
@Table(name="has_seguros")
@NamedQuery(name="HasSeguros.findAll", query="SELECT a FROM HasSeguros a")
public class HasSeguros extends EntidadCamposGeneralesNew implements Serializable {
	private static final long serialVersionUID = 1L;

	public interface SeguroCreation {
	}

	public interface SeguroUpdate {
	}
	
	@Id
	private Integer id;

	@Valid
	@NotNull(groups = {SeguroCreation.class, SeguroUpdate.class}, message = "El código omni del seguro no puede ser nulo")
	@Column(name="codigo_omni")
	private String codigoOmni;

	@Valid
	@NotNull(groups = {SeguroCreation.class, SeguroUpdate.class}, message = "El nombre del seguro no puede ser nulo")
	@Column(name="nombre")
	private String nombre;

	@Column(name="url_icono")
	private String urlIcono;

	@PrePersist
	void preInsert() {
		this.fechaIngreso = new Date();
	}
	
	@PreUpdate
	void preUpdate() {
		this.fechaModificacion = new Date();
	}

	public HasSeguros() {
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

	public String getUrlIcono() {
		return this.urlIcono;
	}

	public void setUrlIcono(String urlIcono) {
		this.urlIcono = urlIcono;
	}
}