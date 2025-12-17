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
import javax.persistence.Transient;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import sasf.net.omapi.utils.EntidadCamposGenerales;
import sasf.net.omapi.utils.Globales;


@Cacheable(false)
@Entity
@Table(name="has_pagos")
@NamedQuery(name="HasPagos.findAll", query="SELECT h FROM HasPagos h")
public class HasPagos extends EntidadCamposGenerales implements Serializable{
	private static final long serialVersionUID = 1L;

	public interface PagoCreation {}

	public interface PagoUpdate {}

	@Valid
	@NotNull(groups = {PagoCreation.class, PagoUpdate.class}, message = "El id de pago no puede ser nulo")
	@EmbeddedId
	private HasPagosPK id;

	@Column(name = "observacion", updatable = true,nullable = true,length = 2000)
	private String observacion;

	@NotNull(groups = {PagoCreation.class}, message = "Url pago no puede ser nulo")
	@NotBlank(groups = {PagoCreation.class}, message = "Url pago no puede estar vacío")
	@Size(max = 1000,message = "Url pago debe tener máximo 1000 caracteres")
	@Column(name = "url_pago", updatable = true,nullable = false,length = 1000)
	private String urlPago;

	@Column(name = "referencia", updatable = true,nullable = true,length = 500)
	private String referencia;

	@Column(name = "fecha_pago", updatable = true,nullable = true)
	private Date fechaPago;

	@NotNull(groups = {PagoCreation.class}, message = "Estado pago no puede ser nulo")
	@NotBlank(groups = {PagoCreation.class}, message = "Estado pago no puede estar vacío")
	@Pattern( regexp = "["+Globales.ESTADO_PAGO_PENDIENTE+Globales.ESTADO_PAGO_PAGADO+"]", message = "Estado pago debe ser "+Globales.ESTADO_PAGO_PENDIENTE+": Pendiente, "+Globales.ESTADO_PAGO_PAGADO+": Pagado")
	@Column(name = "estado_pago", updatable = true,nullable = false,length = 1)
	private String estadoPago;

	@NotNull(groups = {PagoCreation.class}, message = "hagPacienLicencCodigo no puede ser nulo")
	@Column(name = "hag_pacien_licenc_codigo", updatable = true,nullable = false)
	private Integer hagPacienLicencCodigo;

	@NotNull(groups = {PagoCreation.class}, message = "hagPacienCodigo no puede ser nulo")
	@Column(name = "hag_pacien_codigo", updatable = true,nullable = false)
	private Long hagPacienCodigo;

	@Column(name = "has_agenda_codigo",insertable=true, updatable = false,nullable = true)
	private Long hasAgendaCodigo;

	@Column(name = "has_agenda_licenc_codigo",insertable = true, updatable = false,nullable = true)
	private Integer hasAgendaLicencCodigo;

	@NotNull(groups = {PagoCreation.class}, message = "Código forma de pago no puede ser nulo")
	@Column(name = "age_formas_pagos_codigo", updatable = true,nullable = false)
	private Integer ageFormasPagosCodigo;

	@NotNull(groups = {PagoCreation.class}, message = "Código de licenciatario de forma de pago no puede ser nulo")
	@Column(name = "age_formas_pagos_licenc_codigo",updatable = true,nullable = false)
	private Integer ageFormasPagosLicencCodigo;


//	@JoinColumns({
//        @JoinColumn(name = "has_agenda_codigo", referencedColumnName = "codigo"),
//        @JoinColumn(name = "has_agenda_licenc_codigo", referencedColumnName = "age_licenc_codigo")})
//	@ManyToOne(optional = true, fetch=FetchType.LAZY)
	@Transient
	private HasAgendas hasAgendas;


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

	public HasPagos() {
		super();
	}

	public HasPagos(
			@Valid @NotNull(groups = { PagoCreation.class,
					PagoUpdate.class }, message = "El id de pago no puede ser nulo") HasPagosPK id,
			String observacion,
			@NotNull(groups = PagoCreation.class, message = "Url pago no puede ser nulo") @NotBlank(groups = PagoCreation.class, message = "Url pago no puede estar vacío") @Size(max = 1000, message = "Url pago debe tener máximo 1000 caracteres") String urlPago,
			String referencia, Date fechaPago,
			@NotNull(groups = PagoCreation.class, message = "Estado pago no puede ser nulo") @NotBlank(groups = PagoCreation.class, message = "Estado pago no puede estar vacío") @Pattern(regexp = "[PA]", message = "Estado pago debe ser P: Pendiente, A: Pagado") String estadoPago,
			@NotNull(groups = PagoCreation.class, message = "hagPacienLicencCodigo no puede ser nulo") Integer hagPacienLicencCodigo,
			@NotNull(groups = PagoCreation.class, message = "hagPacienCodigo no puede ser nulo") Long hagPacienCodigo,
			@NotNull(groups = PagoCreation.class, message = "hasAgendaCodigo no puede ser nulo") Long hasAgendaCodigo,
			@NotNull(groups = PagoCreation.class, message = "hasAgendaLicencCodigo no puede ser nulo") Integer hasAgendaLicencCodigo,
			Long usuarioIngreso, Date fechaIngreso, String estado) {
		super();
		this.id = id;
		this.observacion = observacion;
		this.urlPago = urlPago;
		this.referencia = referencia;
		this.fechaPago = fechaPago;
		this.estadoPago = estadoPago;
		this.hagPacienLicencCodigo = hagPacienLicencCodigo;
		this.hagPacienCodigo = hagPacienCodigo;
		this.hasAgendaCodigo = hasAgendaCodigo;
		this.hasAgendaLicencCodigo = hasAgendaLicencCodigo;
		this.usuarioIngreso = usuarioIngreso;
		this.fechaIngreso = fechaIngreso;
		this.estado = estado;
	}

	public HasPagosPK getId() {
		return id;
	}

	public void setId(HasPagosPK id) {
		this.id = id;
	}

	public String getObservacion() {
		return observacion;
	}

	public void setObservacion(String observacion) {
		this.observacion = observacion;
	}

	public String getUrlPago() {
		return urlPago;
	}

	public void setUrlPago(String urlPago) {
		this.urlPago = urlPago;
	}

	public String getReferencia() {
		return referencia;
	}

	public void setReferencia(String referencia) {
		this.referencia = referencia;
	}

	public Date getFechaPago() {
		return fechaPago;
	}

	public void setFechaPago(Date fechaPago) {
		this.fechaPago = fechaPago;
	}

	public String getEstadoPago() {
		return estadoPago;
	}

	public void setEstadoPago(String estadoPago) {
		this.estadoPago = estadoPago;
	}

	public Integer getHagPacienLicencCodigo() {
		return hagPacienLicencCodigo;
	}

	public void setHagPacienLicencCodigo(Integer hagPacienLicencCodigo) {
		this.hagPacienLicencCodigo = hagPacienLicencCodigo;
	}

	public Long getHagPacienCodigo() {
		return hagPacienCodigo;
	}

	public void setHagPacienCodigo(Long hagPacienCodigo) {
		this.hagPacienCodigo = hagPacienCodigo;
	}

	public Long getHasAgendaCodigo() {
		return hasAgendaCodigo;
	}

	public void setHasAgendaCodigo(Long hasAgendaCodigo) {
		this.hasAgendaCodigo = hasAgendaCodigo;
	}

	public Integer getHasAgendaLicencCodigo() {
		return hasAgendaLicencCodigo;
	}

	public void setHasAgendaLicencCodigo(Integer hasAgendaLicencCodigo) {
		this.hasAgendaLicencCodigo = hasAgendaLicencCodigo;
	}

	public HasAgendas getHasAgendas() {
		return hasAgendas;
	}

	public void setHasAgendas(HasAgendas hasAgendas) {
		this.hasAgendas = hasAgendas;
	}

	public Integer getAgeFormasPagosCodigo() {
		return ageFormasPagosCodigo;
	}

	public void setAgeFormasPagosCodigo(Integer ageFormasPagosCodigo) {
		this.ageFormasPagosCodigo = ageFormasPagosCodigo;
	}

	public Integer getAgeFormasPagosLicencCodigo() {
		return ageFormasPagosLicencCodigo;
	}

	public void setAgeFormasPagosLicencCodigo(Integer ageFormasPagosLicencCodigo) {
		this.ageFormasPagosLicencCodigo = ageFormasPagosLicencCodigo;
	}
}
