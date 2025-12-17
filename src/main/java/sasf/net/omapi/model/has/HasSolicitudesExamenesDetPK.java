package sasf.net.omapi.model.has;

import java.io.Serializable;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.validation.constraints.NotNull;

import sasf.net.omapi.model.has.HasAgendas.AgendaCreation;
import sasf.net.omapi.model.has.HasAgendas.AgendaUpdate;
import sasf.net.omapi.model.has.HasSolicitudesExamenesDet.SolicitudExamenDetCreation;
import sasf.net.omapi.model.has.HasSolicitudesExamenesDet.SolicitudExamenDetUpdate;

@Embeddable
public class HasSolicitudesExamenesDetPK implements Serializable{
	private static final long serialVersionUID = 1L;

	@NotNull(groups = {SolicitudExamenDetUpdate.class}, message = "El código del detalle de solicitud de examen no puede ser nulo")
	@Column(name="codigo",length = 5,nullable = true,updatable = false)
	private Long codigo;

	@NotNull(groups = {SolicitudExamenDetCreation.class, SolicitudExamenDetUpdate.class}, message = "El código de la cabecera de solicitud de examen no puede ser nulo")
	@Column(name="has_so_cab_codigo",length = 5,nullable = false,updatable = false)
	private Long hasSoCabCodigo;

	@NotNull(groups = {AgendaCreation.class, AgendaUpdate.class}, message = "El código del licenciatario no puede ser nulo")
	@Column(name="has_so_cab_age_licenc_codigo",length = 5,nullable = false,updatable = false)
	private Long hasSoCabAgeLicencCodigo;

	public HasSolicitudesExamenesDetPK() {
		super();
	}

	public HasSolicitudesExamenesDetPK(@NotNull(groups = { SolicitudExamenDetCreation.class,
			SolicitudExamenDetUpdate.class }, message = "El código del detalle de solicitud de examen no puede ser nulo") Long codigo,
			@NotNull(groups = { SolicitudExamenDetCreation.class,
					SolicitudExamenDetUpdate.class }, message = "El código de la cabecera de solicitud de examen no puede ser nulo") Long hasSoCabCodigo,
			@NotNull(groups = { AgendaCreation.class,
					AgendaUpdate.class }, message = "El código del licenciatario no puede ser nulo") Long hasSoCabAgeLicencCodigo) {
		super();
		this.codigo = codigo;
		this.hasSoCabCodigo = hasSoCabCodigo;
		this.hasSoCabAgeLicencCodigo = hasSoCabAgeLicencCodigo;
	}

	public Long getCodigo() {
		return codigo;
	}

	public void setCodigo(Long codigo) {
		this.codigo = codigo;
	}

	public Long getHasSoCabCodigo() {
		return hasSoCabCodigo;
	}

	public void setHasSoCabCodigo(Long hasSoCabCodigo) {
		this.hasSoCabCodigo = hasSoCabCodigo;
	}

	public Long getHasSoCabAgeLicencCodigo() {
		return hasSoCabAgeLicencCodigo;
	}

	public void setHasSoCabAgeLicencCodigo(Long hasSoCabAgeLicencCodigo) {
		this.hasSoCabAgeLicencCodigo = hasSoCabAgeLicencCodigo;
	}

	@Override
	public int hashCode() {
		return Objects.hash(codigo, hasSoCabAgeLicencCodigo, hasSoCabCodigo);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if ((obj == null) || (getClass() != obj.getClass()))
			return false;
		HasSolicitudesExamenesDetPK other = (HasSolicitudesExamenesDetPK) obj;
		return Objects.equals(codigo, other.codigo)
				&& Objects.equals(hasSoCabAgeLicencCodigo, other.hasSoCabAgeLicencCodigo)
				&& Objects.equals(hasSoCabCodigo, other.hasSoCabCodigo);
	}
}
