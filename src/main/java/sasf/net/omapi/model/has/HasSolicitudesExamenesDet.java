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
import javax.validation.constraints.Size;

import sasf.net.omapi.model.has.HasAgendas.AgendaCreation;
import sasf.net.omapi.utils.EntidadCamposGenerales;

@Cacheable(false)
@Entity
@Table(name="has_solicitudes_examenes_det")
@NamedQuery(name="HasSolicitudesExamenesDet.findAll", query="SELECT h FROM HasSolicitudesExamenesDet h")
public class HasSolicitudesExamenesDet extends EntidadCamposGenerales implements Serializable, Comparable<HasSolicitudesExamenesDet>{
	private static final long serialVersionUID = 1L;

	public interface SolicitudExamenDetCreation{}

	public interface SolicitudExamenDetUpdate{}

	@Valid
	@NotNull(groups = {SolicitudExamenDetCreation.class, SolicitudExamenDetUpdate.class}, message = "El id del detalle de la solicitud de examen no puede ser nulo")
	@EmbeddedId
	private HasSolicitudesExamenesDetPK id;

	@Size(max = 1000, message = "Notas debe tener máximo 1000 caracteres")
	@Column(name = "notas", updatable = true, nullable = false, length=1000)
	private String notas;

	@Size(max = 1000, message = "Comentarios debe tener máximo 1000 caracteres")
	@Column(name = "comentarios", updatable = true, nullable = false, length=1000)
	private String comentarios;

	@Column(name = "has_id_examen", updatable=true, nullable=false)
	@NotNull(groups= {AgendaCreation.class},message="Id del examen no puede ser nulo")
	private Long hasIdExamen;

	@NotBlank(groups = {AgendaCreation.class}, message = "Descripción no puede estar vacío")
	@NotNull(groups= {AgendaCreation.class},message="Descripción no puede ser nulo")
	@Size(max = 1000,message = "Descripción debe tener máximo 1000 caracter")
	@Column(name = "descripcion", updatable = true, nullable = false, length=1000)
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

	public HasSolicitudesExamenesDet() {
		super();
	}

	public HasSolicitudesExamenesDet(@Valid @NotNull(groups = { SolicitudExamenDetCreation.class,
			SolicitudExamenDetUpdate.class }, message = "El id del detalle de la solicitud de examen no puede ser nulo") HasSolicitudesExamenesDetPK id,
			@Size(max = 1000, message = "Notas debe tener máximo 1000 caracteres") String notas,
			@Size(max = 1000, message = "Comentarios debe tener máximo 1000 caracteres") String comentarios,
			@NotNull(groups = AgendaCreation.class, message = "Id del examen no puede ser nulo") Long hasIdExamen,
			@NotBlank(groups = AgendaCreation.class, message = "Descripción no puede estar vacío") @NotNull(groups = AgendaCreation.class, message = "Descripción no puede ser nulo") @Size(max = 1000, message = "Descripción debe tener máximo 1000 caracter") String descripcion) {
		super();
		this.id = id;
		this.notas = notas;
		this.comentarios = comentarios;
		this.hasIdExamen = hasIdExamen;
		this.descripcion = descripcion;
	}

	public HasSolicitudesExamenesDetPK getId() {
		return id;
	}

	public void setId(HasSolicitudesExamenesDetPK id) {
		this.id = id;
	}

	public String getNotas() {
		return notas;
	}

	public void setNotas(String notas) {
		this.notas = notas;
	}

	public String getComentarios() {
		return comentarios;
	}

	public void setComentarios(String comentarios) {
		this.comentarios = comentarios;
	}

	public Long getHasIdExamen() {
		return hasIdExamen;
	}

	public void setHasIdExamen(Long hasIdExamen) {
		this.hasIdExamen = hasIdExamen;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	@Override
	public int compareTo(HasSolicitudesExamenesDet o) {
		String headerA = this.descripcion.split(" - ")[0];
		String headerB = o.descripcion.split(" - ")[0];
		int headerCompare = headerA.compareTo(headerB);
		if (headerCompare!=0) {
			return headerCompare;
		} else {
			boolean containsOtherA = this.descripcion.contains("NOTA")||this.descripcion.contains("OTROS")||this.descripcion.contains("OTROS ESTUDIOS");
			boolean containsOtherB = o.descripcion.contains("NOTA")||o.descripcion.contains("OTROS")||o.descripcion.contains("OTROS ESTUDIOS");;

			if (!containsOtherA && containsOtherB) {
				return -1;
			} else if (containsOtherA && !containsOtherB) {
				return 1;
			} else {
				return 0;
			}
		}
	}

}
