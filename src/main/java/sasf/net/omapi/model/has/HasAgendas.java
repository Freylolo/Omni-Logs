package sasf.net.omapi.model.has;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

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
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import sasf.net.omapi.utils.EntidadCamposGenerales;
import sasf.net.omapi.utils.Globales;


@Cacheable(false)
@Entity
@Table(name="has_agendas")
@NamedQuery(name="HasAgendas.findAll", query="SELECT h FROM HasAgendas h")
public class HasAgendas extends EntidadCamposGenerales implements Serializable{
	private static final long serialVersionUID = 1L;

	public interface AgendaCreation {}

	public interface AgendaUpdate {}

	@Valid
	@NotNull(groups = {AgendaCreation.class, AgendaUpdate.class}, message = "El id de agenda no puede ser nulo")
	@EmbeddedId
	private HasAgendasPK id;

	@Column(name = "diagnostico", updatable = true,nullable = false,length = 200)
	private String diagnostico;

	@NotNull(groups = {AgendaCreation.class}, message = "Fecha no puede ser nulo")
	@Column(name = "fecha", updatable = true,nullable = false)
	private Date fecha;

	@NotNull(groups = {AgendaCreation.class}, message = "Hora no puede ser nulo")
	@Column(name = "hora", updatable = true,nullable = false)
	private Date hora;


	@Column(name = "fecha_anterior", updatable = true,nullable = true)
	private Date fechaAnterior;


	@Column(name = "hora_anterior", updatable = true,nullable = true)
	private Date horaAnterior;

	@NotNull(groups = {AgendaCreation.class}, message = "Duración no puede ser nulo")
	@Column(name = "duracion", updatable = true,nullable = false,scale = 4,precision = 0)
	@Digits(integer = 4,fraction = 0,message = "Duración debe tener máximo 4 digitos")
	private Integer duracion;

	@Column(name = "observacion", updatable = true,nullable = true,length = 200)
	private String observacion;

	@NotNull(groups = {AgendaCreation.class}, message = "HagPacienCodigo no puede ser nulo")
	@Column(name = "hag_pacien_codigo", updatable = true,nullable = false)
	private Long hagPacienCodigo;

	@NotNull(groups = {AgendaCreation.class}, message = "HagPacienLicencCodigo no puede ser nulo")
	@Column(name = "hag_pacien_licenc_codigo", updatable = true,nullable = false)
	private Integer hagPacienLicencCodigo;

	@NotNull(groups = {AgendaCreation.class}, message = "Estado agenda no puede ser nulo")
	@NotBlank(groups = {AgendaCreation.class}, message = "Estado agenda no puede estar vacío")
	@Pattern( regexp = "["+Globales.ESTADO_AGENDA_CANCELADA+Globales.ESTADO_AGENDA_FINALIZADA+Globales.ESTADO_AGENDA_PENDIENTE+Globales.ESTADO_AGENDA_PROGRAMADA+Globales.ESTADO_AGENDA_INGRESADA+Globales.ESTADO_AGENGA_PAGADA+"]", message = "Estado agenda debe ser "+Globales.ESTADO_AGENDA_CANCELADA+": Cancelada, "+Globales.ESTADO_AGENDA_FINALIZADA+": Finalizada, "+Globales.ESTADO_AGENDA_PENDIENTE+": Pendiente, "+Globales.ESTADO_AGENGA_PAGADA+": Pagada, "+ Globales.ESTADO_AGENDA_PROGRAMADA+": Programada o "+ Globales.ESTADO_AGENDA_INGRESADA+": Ingresada")
	@Column(name = "estado_agenda", updatable = true,nullable = false,length = 1)
	private String estadoAgenda;

	@Column(name = "has_sol_me_codigo", updatable = true,nullable = true)
	private Long hasSolMeCodigo;

	@Column(name = "has_sol_me_age_licenc_codigo", updatable = true,nullable = true)
	private Integer hasSolMeAgeLicencCodigo;

	@Column(name = "lat_actual", updatable = true,nullable = true,length=50)
	private String latActual;

	@Column(name = "lng_actual", updatable = true,nullable = true, length=50)
	private String lngActual;

	@Column(name = "hag_equ_me_codigo", updatable = true,nullable = false)
	private Long hagEquMeCodigo;

	@Column(name = "hag_equ_me_licenc_codigo", updatable = true,nullable = false)
	private Integer hagEquMeLicencCodigo;

	@Transient
	private List<?> hagEquMe;

	@Transient
	private List<?> hagPaciente;

	@Transient
	private String nombrePaciente;
	@Transient
	private String cedulaPaciente;
	@Transient
	private Date horaFin;
	@Transient
	private Integer diaSemana;

	@PrePersist
	void preInsert() {
		this.fechaIngreso = new Date();
		this.fechaEstado = new Date();
		this.estadoAgenda=Globales.ESTADO_AGENDA_INGRESADA;
	}

	@PreUpdate
	void preUpdate() {
		this.fechaModificacion = new Date();
		if(this.estado != null){
			this.fechaEstado = new Date();
		}
	}

	public HasAgendas() {
		super();
	}

	public HasAgendas(
			@Valid @NotNull(groups = { AgendaCreation.class,
					AgendaUpdate.class }, message = "El id de agenda no puede ser nulo") HasAgendasPK id,
			@NotNull(groups = AgendaCreation.class, message = "Diagnóstico no puede ser nulo") @NotBlank(groups = AgendaCreation.class, message = "Diagnóstico no puede estar vacío") @Size(max = 200, message = "Diagnóstico debe tener máximo 200 caracteres") String diagnostico,
			@NotNull(groups = AgendaCreation.class, message = "Fecha no puede ser nulo") Date fecha,
			@NotNull(groups = AgendaCreation.class, message = "Hora no puede ser nulo") Date hora, Date fechaAnterior,
			Date horaAnterior,
			@NotNull(groups = AgendaCreation.class, message = "Duración no puede ser nulo") @Digits(integer = 4, fraction = 0, message = "Duración debe tener máximo 4 digitos") Integer duracion,
			String observacion,
			@NotNull(groups = AgendaCreation.class, message = "HagPacienCodigo no puede ser nulo") Long hagPacienCodigo,
			@NotNull(groups = AgendaCreation.class, message = "HagPacienLicencCodigo no puede ser nulo") Integer hagPacienLicencCodigo,
			@NotNull(groups = AgendaCreation.class, message = "Estado agenda no puede ser nulo") @NotBlank(groups = AgendaCreation.class, message = "Estado agenda no puede estar vacío") @Pattern(regexp = "[CFEPI]", message = "Estado agenda debe ser C: Cancelada, F: Finalizada, E: Pendiente, P: Programada o I: Ingresada") String estadoAgenda,
			Long hasSolMeCodigo, Integer hasSolMeAgeLicencCodigo, String latActual, String lngActual,
			List<?> hagPaciente, String nombrePaciente,
			String cedulaPaciente, Date horaFin, Integer diaSemana, Long usuarioIngreso, Date fechaIngreso,Long usuarioModificacion, Date fechaModificacion, String estado) {
		super();
		this.id = id;
		this.diagnostico = diagnostico;
		this.fecha = fecha;
		this.hora = hora;
		this.fechaAnterior = fechaAnterior;
		this.horaAnterior = horaAnterior;
		this.duracion = duracion;
		this.observacion = observacion;
		this.hagPacienCodigo = hagPacienCodigo;
		this.hagPacienLicencCodigo = hagPacienLicencCodigo;
		this.estadoAgenda = estadoAgenda;
		this.hasSolMeCodigo = hasSolMeCodigo;
		this.hasSolMeAgeLicencCodigo = hasSolMeAgeLicencCodigo;
		this.latActual = latActual;
		this.lngActual = lngActual;
		this.hagPaciente = hagPaciente;
		this.nombrePaciente = nombrePaciente;
		this.cedulaPaciente = cedulaPaciente;
		this.horaFin = horaFin;
		this.diaSemana = diaSemana;
		this.usuarioIngreso = usuarioIngreso;
		this.fechaIngreso = fechaIngreso;
		this.usuarioModificacion = usuarioModificacion;
		this.fechaModificacion = fechaModificacion;
		this.estado = estado;
	}

	public HasAgendasPK getId() {
		return id;
	}

	public void setId(HasAgendasPK id) {
		this.id = id;
	}

	public String getDiagnostico() {
		return diagnostico;
	}

	public void setDiagnostico(String diagnostico) {
		this.diagnostico = diagnostico;
	}

	public Date getFecha() {
		return fecha;
	}

	public void setFecha(Date fecha) {
		this.fecha = fecha;
	}

	public Date getHora() {
		return hora;
	}

	public void setHora(Date hora) {
		this.hora = hora;
	}

	public Date getFechaAnterior() {
		return fechaAnterior;
	}

	public void setFechaAnterior(Date fechaAnterior) {
		this.fechaAnterior = fechaAnterior;
	}

	public Date getHoraAnterior() {
		return horaAnterior;
	}

	public void setHoraAnterior(Date horaAnterior) {
		this.horaAnterior = horaAnterior;
	}

	public Integer getDuracion() {
		return duracion;
	}

	public void setDuracion(Integer duracion) {
		this.duracion = duracion;
	}

	public String getObservacion() {
		return observacion;
	}

	public void setObservacion(String observacion) {
		this.observacion = observacion;
	}


	public Long getHagPacienCodigo() {
		return hagPacienCodigo;
	}

	public void setHagPacienCodigo(Long hagPacienCodigo) {
		this.hagPacienCodigo = hagPacienCodigo;
	}

	public Integer getHagPacienLicencCodigo() {
		return hagPacienLicencCodigo;
	}

	public void setHagPacienLicencCodigo(Integer hagPacienLicencCodigo) {
		this.hagPacienLicencCodigo = hagPacienLicencCodigo;
	}

	public String getEstadoAgenda() {
		return estadoAgenda;
	}

	public void setEstadoAgenda(String estadoAgenda) {
		this.estadoAgenda = estadoAgenda;
	}


	public String getNombrePaciente() {
		return nombrePaciente;
	}

	public void setNombrePaciente(String nombrePaciente) {
		this.nombrePaciente = nombrePaciente;
	}

	public String getCedulaPaciente() {
		return cedulaPaciente;
	}

	public void setCedulaPaciente(String cedulaPaciente) {
		this.cedulaPaciente = cedulaPaciente;
	}

	public Date getHoraFin() {
		return horaFin;
	}

	public void setHoraFin(Date horaFin) {
		this.horaFin = horaFin;
	}

	public Integer getDiaSemana() {
		return diaSemana;
	}

	public void setDiaSemana(Integer diaSemana) {
		this.diaSemana = diaSemana;
	}

	public Long getHasSolMeCodigo() {
		return hasSolMeCodigo;
	}

	public void setHasSolMeCodigo(Long hasSolMeCodigo) {
		this.hasSolMeCodigo = hasSolMeCodigo;
	}

	public Integer getHasSolMeAgeLicencCodigo() {
		return hasSolMeAgeLicencCodigo;
	}

	public void setHasSolMeAgeLicencCodigo(Integer hasSolMeAgeLicencCodigo) {
		this.hasSolMeAgeLicencCodigo = hasSolMeAgeLicencCodigo;
	}

	public String getLatActual() {
		return latActual;
	}

	public void setLatActual(String latActual) {
		this.latActual = latActual;
	}

	public String getLngActual() {
		return lngActual;
	}

	public void setLngActual(String lngActual) {
		this.lngActual = lngActual;
	}

	public List<?> getHagPaciente() {
		return hagPaciente;
	}

	public void setHagPaciente(List<?> hagPaciente) {
		this.hagPaciente = hagPaciente;
	}
    public String getFechaF(){
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
        return formatter.format(fecha);
    }
    public String getHoraF(){
        SimpleDateFormat formatter = new SimpleDateFormat("HH:mm");
        return formatter.format(hora);
    }

	public Long getHagEquMeCodigo() {
		return hagEquMeCodigo;
	}

	public void setHagEquMeCodigo(Long hagEquMeCodigo) {
		this.hagEquMeCodigo = hagEquMeCodigo;
	}

	public Integer getHagEquMeLicencCodigo() {
		return hagEquMeLicencCodigo;
	}

	public void setHagEquMeLicencCodigo(Integer hagEquMeLicencCodigo) {
		this.hagEquMeLicencCodigo = hagEquMeLicencCodigo;
	}

	public List<?> getHagEquMe() {
		return hagEquMe;
	}

	public void setHagEquMe(List<?> hagEquMe) {
		this.hagEquMe = hagEquMe;
	}

}
