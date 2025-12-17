package sasf.net.omapi.model.has;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.NamedQuery;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import sasf.net.omapi.utils.EntidadCamposGenerales;

@Cacheable(false)
@Entity
@Table(name="has_metodos_pago")
@NamedQuery(name="HasMetodosPago.findAll", query="SELECT h FROM HasMetodosPago h")
public class HasMetodosPago extends EntidadCamposGenerales implements Serializable{
	private static final long serialVersionUID = 1L;

	public interface MetodoPagoCreation {}

	public interface MetodoPagoUpdate {}
	
	@Valid
	@NotNull(groups = {MetodoPagoCreation.class, MetodoPagoUpdate.class}, message = "El id de método de pago no puede ser nulo")
	@EmbeddedId
	private HasMetodosPagosPK id;

	@NotNull(groups = {MetodoPagoCreation.class, MetodoPagoUpdate.class}, message = "El código omni no puede ser nulo")
	@NotBlank(groups = {MetodoPagoCreation.class, MetodoPagoUpdate.class}, message = "El código omni no puede estar vacío")
	@Column(name = "codigo_omni", updatable = true,nullable = false)
	private String codigoOmni;
	
	@NotNull(groups = {MetodoPagoCreation.class, MetodoPagoUpdate.class}, message = "La descripción no puede ser nulo")
	@NotBlank(groups = {MetodoPagoCreation.class, MetodoPagoUpdate.class}, message = "La descripción no puede estar vacío")
	@Column(name = "descripcion", updatable = true,nullable = false)
	private String descripcion;
	
	
	
	public HasMetodosPagosPK getId() {
		return id;
	}

	public void setId(HasMetodosPagosPK id) {
		this.id = id;
	}

	public String getCodigoOmni() {
		return codigoOmni;
	}

	public void setCodigoOmni(String codigoOmni) {
		this.codigoOmni = codigoOmni;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	@PrePersist
	void preInsert() {
		this.fechaIngreso = new Date();
		this.fechaEstado = new Date();
	}

	@PreUpdate
	void preUpdate() {
		this.fechaModificacion = new Date();
		if(this.estado != null){
			this.fechaEstado = new Date();
		}
	}
}
