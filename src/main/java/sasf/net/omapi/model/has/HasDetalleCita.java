package sasf.net.omapi.model.has;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import sasf.net.omapi.model.has.transfer.IngresoCita;
import sasf.net.omapi.utils.EntidadCamposGeneralesNew;

import java.util.Date;


/**
 * The persistent class for the age_seguros database table.
 * 
 */
@Cacheable(false)
@Entity
@Table(name="has_detalle_cita")
@NamedQuery(name="HasDetalleCita.findAll", query="SELECT a FROM HasSeguros a")
public class HasDetalleCita extends EntidadCamposGeneralesNew implements Serializable {
	private static final long serialVersionUID = 1L;

	public interface DetalleCitaCreation {
	}

	public interface DetalleCitaUpdate {
	}
	
	@Valid
	@NotNull(groups = DetalleCitaUpdate.class, message = "El código del detalle cita no puede ser nulo")
	@EmbeddedId
	private HasDetalleCitaPK id;

	@Valid
	@Column(name="has_agendas_licenc_codigo")
	private Integer hasAgendasLicencCodigo;
	
	@Valid
	@Column(name="has_agendas_codigo")
	private Long hasAgendasCodigo;

	@Valid
	@Column(name="medico")
	private String medico;

	@Valid
	@Column(name="sucursal")
	private String sucursal;

	@Valid
	@Column(name="direccion")
	private String direccion;

	@Valid
	@Column(name="telefono")
	private String telefono;

	@Valid
	@Column(name="has_especialidad_id")
	private Integer hasEspecialidadId;

	@Valid
	@Column(name="has_seguros_id")
	private Integer hasSegurosId;

	@Valid
	@Column(name="codigo_cita")
	private Long codigoCita;

	@Valid
	@Column(name="otro_seguro")
	private String otroSeguro;

	public String getOtroSeguro() {
		return otroSeguro;
	}

	public void setOtroSeguro(String otroSeguro) {
		this.otroSeguro = otroSeguro;
	}

	@PrePersist
	void preInsert() {
		this.fechaIngreso = new Date();
	}
	
	@PreUpdate
	void preUpdate() {
		this.fechaModificacion = new Date();
	}

	public HasDetalleCita(
			@Valid @NotNull(groups = DetalleCitaUpdate.class, message = "El código del detalle cita no puede ser nulo") HasDetalleCitaPK id,
			@Valid Integer hasAgendasLicencCodigo, @Valid Long hasAgendasCodigo, @Valid String medico,
			@Valid String sucursal, @Valid String direccion, @Valid String telefono, @Valid Integer hasEspecialidadId,
			@Valid Integer hasSegurosId, @Valid Long codigoCita, String otroSeguro) {
		this.id = id;
		this.hasAgendasLicencCodigo = hasAgendasLicencCodigo;
		this.hasAgendasCodigo = hasAgendasCodigo;
		this.medico = medico;
		this.sucursal = sucursal;
		this.direccion = direccion;
		this.telefono = telefono;
		this.hasEspecialidadId = hasEspecialidadId;
		this.hasSegurosId = hasSegurosId;
		this.codigoCita = codigoCita;
		this.otroSeguro = otroSeguro;
	}
	public HasDetalleCita(IngresoCita cita) {
		this.id = cita.getId();
		this.hasAgendasLicencCodigo = cita.getHasAgendasLicencCodigo();
		this.hasAgendasCodigo = cita.getHasAgendasCodigo();
		this.medico = cita.getMedico();
		this.sucursal = cita.getSucursal();
		this.direccion = cita.getDireccion();
		this.telefono = cita.getTelefono();
		this.hasEspecialidadId = cita.getHasEspecialidadId();
		this.hasSegurosId = cita.getHasSegurosId();
		this.codigoCita = cita.getCodigoCita();
		this.estado = cita.getEstado();
		this.fechaIngreso = cita.getFechaIngreso();
		this.fechaModificacion = cita.getFechaModificacion();
		this.usuarioIngreso = cita.getUsuarioIngreso();
		this.usuarioModificacion = cita.getUsuarioModificacion();
		this.otroSeguro = cita.getOtroSeguro();
	}

	public HasDetalleCita() {
	}

	public HasDetalleCitaPK getId() {
		return this.id;
	}

	public void setId(HasDetalleCitaPK id) {
		this.id = id;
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
	public Integer getHasAgendasLicencCodigo() {
		return hasAgendasLicencCodigo;
	}

	public void setHasAgendasLicencCodigo(Integer hasAgendasLicencCodigo) {
		this.hasAgendasLicencCodigo = hasAgendasLicencCodigo;
	}

	public Long getHasAgendasCodigo() {
		return hasAgendasCodigo;
	}

	public void setHasAgendasCodigo(Long hasAgendasCodigo) {
		this.hasAgendasCodigo = hasAgendasCodigo;
	}

	public String getMedico() {
		return medico;
	}

	public void setMedico(String medico) {
		this.medico = medico;
	}

	public String getSucursal() {
		return sucursal;
	}

	public void setSucursal(String sucursal) {
		this.sucursal = sucursal;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	public Integer getHasEspecialidadId() {
		return hasEspecialidadId;
	}

	public void setHasEspecialidadId(Integer hasEspecialidadId) {
		this.hasEspecialidadId = hasEspecialidadId;
	}

	public Integer getHasSegurosId() {
		return hasSegurosId;
	}

	public void setHasSegurosId(Integer hasSegurosId) {
		this.hasSegurosId = hasSegurosId;
	}

	public Long getCodigoCita() {
		return codigoCita;
	}

	public void setCodigoCita(Long codigoCita) {
		this.codigoCita = codigoCita;
	}


}