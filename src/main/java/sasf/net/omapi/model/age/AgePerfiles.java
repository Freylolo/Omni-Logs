package sasf.net.omapi.model.age;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import sasf.net.omapi.utils.EntidadCamposGenerales;

import java.util.Date;

/**
 * The persistent class for the age_perfiles database table.
 * 
 */
@Cacheable(false)
@Entity
@Table(name = "age_perfiles")
@NamedQuery(name = "AgePerfiles.findAll", query = "SELECT a FROM AgePerfiles a")
public class AgePerfiles extends EntidadCamposGenerales implements Serializable {

	public interface PerfilCreation {
	}

	public interface PerfilUpdate {
	}

	private static final long serialVersionUID = 1L;

	@Valid
	@NotNull(groups = {PerfilCreation.class, PerfilUpdate.class}, message = "El código del perfil no puede ser nulo")
	@EmbeddedId
	private AgePerfilesPK id;

	@NotNull(groups = PerfilCreation.class, message = "La descripción no puede ser nula")
	@NotBlank(groups = {PerfilCreation.class/*, PerfilUpdate.class*/}, message = "La descripción no puede ser nula")
	private String descripcion;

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

	public AgePerfiles() {
	}

	public AgePerfiles(@Valid @NotNull(groups = { PerfilCreation.class,
			PerfilUpdate.class }, message = "El código del perfil no puede ser nulo") AgePerfilesPK id) {
		super();
		this.id = id;
	}

	public AgePerfilesPK getId() {
		return this.id;
	}

	public void setId(AgePerfilesPK id) {
		this.id = id;
	}

	public String getDescripcion() {
		return this.descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

}