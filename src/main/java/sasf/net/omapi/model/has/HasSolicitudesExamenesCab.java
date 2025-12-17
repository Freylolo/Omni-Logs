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

import sasf.net.omapi.utils.EntidadCamposGenerales;
import sasf.net.omapi.utils.Globales;

@Cacheable(false)
@Entity
@Table(name="has_solicitudes_examenes_cab")
@NamedQuery(name="HasSolicitudesExamenesCab.findAll", query="SELECT h FROM HasSolicitudesExamenesCab h")
public class HasSolicitudesExamenesCab extends EntidadCamposGenerales implements Serializable{
	private static final long serialVersionUID = 1L;

	public interface SolicitudExamenCabCreation{}

	public interface SolicitudExamenCabUpdate{}

	@Valid
	@NotNull(groups = {SolicitudExamenCabCreation.class, SolicitudExamenCabUpdate.class}, message = "El id de la cabecera de la solicitud de examen no puede ser nulo")
	@EmbeddedId
	private HasSolicitudesExamenesCabPK id;

	@NotNull(groups= {SolicitudExamenCabCreation.class},message="Código del colaborador no puede ser nulo")
	@Column(name = "hag_colab_codigo", updatable = true, nullable = false)
	private Long hagColabCodigo;

	@NotNull(groups= {SolicitudExamenCabCreation.class},message="Licenciatario del colaborador no puede ser nulo")
	@Column(name = "hag_colab_age_licenc_codigo", updatable = true, nullable = false)
	private Long hagColabAgeLicencCodigo;

	@Column(name = "hag_pacien_codigo", updatable = true, nullable = true)
	private Long hagPacienCodigo;

	@Column(name = "hag_pacien_age_licenc_codigo", updatable = true, nullable = true)
	private Long hagPacienAgeLicencCodigo;

	@NotNull(groups= {SolicitudExamenCabCreation.class},message="La fecha de solicitud no puede ser nulo")
	@Column(name = "fecha_solicitud", updatable = true, nullable = false)
	private Date fechaSolicitud;

	@Pattern( regexp = "["+Globales.ESTADO_SOLICITUD_EXAMEN_PENDIENTE+Globales.ESTADO_SOLICITUD_EXAMEN_PROCESADO+"]", message = "Estado solicitud debe ser "+Globales.ESTADO_SOLICITUD_EXAMEN_PENDIENTE+": Pendiente o "+Globales.ESTADO_SOLICITUD_EXAMEN_PROCESADO+": Procesado")
	@NotNull(groups = {SolicitudExamenCabCreation.class}, message = "El estado de la solicitud de examen no puede ser nulo")
	@NotBlank(groups = {SolicitudExamenCabCreation.class}, message = "El estado de la solicitud de examen no puede ser vacío")
	@Column(name = "estado_solicitud", updatable = true, nullable = false,length = 1)
	private String estadoSolicitud;

	@Pattern( regexp = "["+Globales.SOLICITUD_EXAMEN_LABORATORIO+Globales.SOLICITUD_EXAMEN_RAYOS_X+Globales.SOLICITUD_EXAMEN_RESONANCIA+Globales.SOLICITUD_EXAMEN_TOMOGRAFIA+Globales.SOLICITUD_EXAMEN_GINECOLOGIA+Globales.SOLICITUD_EXAMEN_IMAGENES+"]", message = "Tipo solicitud debe ser "+Globales.SOLICITUD_EXAMEN_LABORATORIO+": Laboratorio, "+Globales.SOLICITUD_EXAMEN_RAYOS_X+": Rayos X, "+Globales.SOLICITUD_EXAMEN_RESONANCIA+": Resonancia Magnética, "+Globales.SOLICITUD_EXAMEN_TOMOGRAFIA+": Tomografía, "+Globales.SOLICITUD_EXAMEN_GINECOLOGIA+": Ginecología, "+Globales.SOLICITUD_EXAMEN_IMAGENES+": Imágenes")
	@NotNull(groups = {SolicitudExamenCabCreation.class}, message = "El tipo de la solicitud de examen no puede ser nulo")
	@NotBlank(groups = {SolicitudExamenCabCreation.class}, message = "El tipo de la solicitud de examen no puede ser vacío")
	@Column(name = "tipo", updatable = true, nullable = false,length = 1)
	private String tipo;

	@Column(name = "nombre", updatable = true, nullable = true,length = 255)
	private String nombre;

	@Pattern(regexp="[0-9 a-z A-Z]{9,11}",message="Ingrese un número de identificación válido")
	@Column(name = "cedula_cliente", updatable = true, nullable = true,length = 13)
	private String cedulaCliente;

	@Pattern( regexp = "["+Globales.GENERO_MASCULINO+Globales.GENERO_FEMENINO+"]", message = "Género debe ser "+Globales.GENERO_MASCULINO+": Masculino, "+Globales.GENERO_FEMENINO+": Femenino")
	@Column(name = "genero", updatable = true, nullable = true,length = 255)
	private String genero;

	@Column(name = "fecha_nacimiento", updatable = true, nullable = true)
	private Date fechaNacimiento;

	@Column(name = "diagnostico", updatable = true, nullable = false, length=255)
	private String diagnostico;
	
	@Column(name = "diagnostico2", updatable = true, nullable = false, length=255)
	private String diagnostico2;
	
	@Column(name = "observaciones", updatable = true, nullable = false, length=255)
	private String observaciones;
	
	@Column(name = "correo_cliente", updatable = true, nullable = false, length=200)
	private String correoCliente;

	@Column(name = "edad", updatable = true, nullable = true)
	private Integer edad;

	@Pattern( regexp = "["+Globales.SI+Globales.NO+"]", message = "Embarazo debe ser "+Globales.SI+": Sí o "+Globales.NO+": No")
	@Column(name = "embarazo", updatable = true, nullable = true, length=1)
	private String embarazo;
	
	@Column(name = "peso", updatable = true, nullable = true)
	private Integer peso;
	
	@Column(name = "tratamiento_antibiotico", updatable = true, nullable = true, length=255)
	private String tratamientoAntibiotico;
	
	@Column(name = "talla", updatable = true, nullable = true, length=255)
	private String talla;
	
	@Transient
	private String nombrePaciente;

	@Transient
	private String cedulaPaciente;

	@Transient
	private String generoPaciente;

	@Transient
	private String hcuPaciente;

	@Transient
	private Integer edadPaciente;

	@Transient
	private String diagnosticoPaciente;

	@Transient
	private String nombreMedico;
	
	@Transient
	private String firmaMedico;
	
	@Transient
	private String especialidad;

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

	public HasSolicitudesExamenesCab() {
		super();
	}

	public HasSolicitudesExamenesCab(@Valid @NotNull(groups = { SolicitudExamenCabCreation.class,
			SolicitudExamenCabUpdate.class }, message = "El id de la cabecera de la solicitud de examen no puede ser nulo") HasSolicitudesExamenesCabPK id,
			@NotNull(groups = SolicitudExamenCabCreation.class, message = "Código del colaborador no puede ser nulo") Long hagColabCodigo,
			@NotNull(groups = SolicitudExamenCabCreation.class, message = "Licenciatario del colaborador no puede ser nulo") Long hagColabAgeLicencCodigo,
			Long hagPacienCodigo, Long hagPacienAgeLicencCodigo,
			@NotNull(groups = SolicitudExamenCabCreation.class, message = "La fecha de solicitud no puede ser nulo") Date fechaSolicitud,
			@Pattern(regexp = "[PR]", message = "Estado solicitud debe ser P: Pendiente o R: Procesado") @NotNull(groups = SolicitudExamenCabCreation.class, message = "El estado de la solicitud de examen no puede ser nulo") @NotBlank(groups = SolicitudExamenCabCreation.class, message = "El estado de la solicitud de examen no puede ser vacío") String estadoSolicitud,
			@Pattern(regexp = "[LXRTG]", message = "Tipo solicitud debe ser L: Laboratorio, X: Rayos X, R: Resonancia Magnética, T: Tomografía, G: Ginecología") @NotNull(groups = SolicitudExamenCabCreation.class, message = "El tipo de la solicitud de examen no puede ser nulo") @NotBlank(groups = SolicitudExamenCabCreation.class, message = "El tipo de la solicitud de examen no puede ser vacío") String tipo,
			String nombre,
			@Pattern(regexp = "[0-9 a-z A-Z]{9,11}", message = "Ingrese un número de identificación válido") String cedulaCliente,
			@Pattern(regexp = "[MF]", message = "Género debe ser M: Masculino, F: Femenino") String genero,
			Date fechaNacimiento, String diagnostico, String correoCliente, Integer edad,
			@Pattern(regexp = "[SN]", message = "Embarazo debe ser S: Sí o N: No") String embarazo, Integer peso,
			String tratamientoAntibiotico, String talla, String nombrePaciente, String cedulaPaciente,
			String generoPaciente, String hcuPaciente, Integer edadPaciente, String diagnosticoPaciente,
			String nombreMedico, String firmaMedico, String especialidad) {
		super();
		this.id = id;
		this.hagColabCodigo = hagColabCodigo;
		this.hagColabAgeLicencCodigo = hagColabAgeLicencCodigo;
		this.hagPacienCodigo = hagPacienCodigo;
		this.hagPacienAgeLicencCodigo = hagPacienAgeLicencCodigo;
		this.fechaSolicitud = fechaSolicitud;
		this.estadoSolicitud = estadoSolicitud;
		this.tipo = tipo;
		this.nombre = nombre;
		this.cedulaCliente = cedulaCliente;
		this.genero = genero;
		this.fechaNacimiento = fechaNacimiento;
		this.diagnostico = diagnostico;
		this.correoCliente = correoCliente;
		this.edad = edad;
		this.embarazo = embarazo;
		this.peso = peso;
		this.tratamientoAntibiotico = tratamientoAntibiotico;
		this.talla = talla;
		this.nombrePaciente = nombrePaciente;
		this.cedulaPaciente = cedulaPaciente;
		this.generoPaciente = generoPaciente;
		this.hcuPaciente = hcuPaciente;
		this.edadPaciente = edadPaciente;
		this.diagnosticoPaciente = diagnosticoPaciente;
		this.nombreMedico = nombreMedico;
		this.firmaMedico = firmaMedico;
		this.especialidad = especialidad;
	}

	public HasSolicitudesExamenesCabPK getId() {
		return id;
	}

	public void setId(HasSolicitudesExamenesCabPK id) {
		this.id = id;
	}

	public Long getHagColabCodigo() {
		return hagColabCodigo;
	}

	public void setHagColabCodigo(Long hagColabCodigo) {
		this.hagColabCodigo = hagColabCodigo;
	}

	public Long getHagColabAgeLicencCodigo() {
		return hagColabAgeLicencCodigo;
	}

	public String getCorreoCliente() {
		return correoCliente;
	}

	public void setCorreoCliente(String correoCliente) {
		this.correoCliente = correoCliente;
	}

	public void setHagColabAgeLicencCodigo(Long hagColabAgeLicencCodigo) {
		this.hagColabAgeLicencCodigo = hagColabAgeLicencCodigo;
	}

	public Long getHagPacienCodigo() {
		return hagPacienCodigo;
	}

	public void setHagPacienCodigo(Long hagPacienCodigo) {
		this.hagPacienCodigo = hagPacienCodigo;
	}

	public Long getHagPacienAgeLicencCodigo() {
		return hagPacienAgeLicencCodigo;
	}

	public void setHagPacienAgeLicencCodigo(Long hagPacienAgeLicencCodigo) {
		this.hagPacienAgeLicencCodigo = hagPacienAgeLicencCodigo;
	}

	public Date getFechaSolicitud() {
		return fechaSolicitud;
	}

	public void setFechaSolicitud(Date fechaSolicitud) {
		this.fechaSolicitud = fechaSolicitud;
	}

	public String getEstadoSolicitud() {
		return estadoSolicitud;
	}

	public void setEstadoSolicitud(String estadoSolicitud) {
		this.estadoSolicitud = estadoSolicitud;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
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

	public String getGeneroPaciente() {
		return generoPaciente;
	}

	public void setGeneroPaciente(String generoPaciente) {
		this.generoPaciente = generoPaciente;
	}

	public String getHcuPaciente() {
		return hcuPaciente;
	}

	public void setHcuPaciente(String hcuPaciente) {
		this.hcuPaciente = hcuPaciente;
	}

	public String getDiagnosticoPaciente() {
		return diagnosticoPaciente;
	}

	public void setDiagnosticoPaciente(String diagnosticoPaciente) {
		this.diagnosticoPaciente = diagnosticoPaciente;
	}

	public Integer getEdad() {
		return edad;
	}

	public void setEdad(Integer edad) {
		this.edad = edad;
	}

	public String getNombreMedico() {
		return nombreMedico;
	}

	public void setNombreMedico(String nombreMedico) {
		this.nombreMedico = nombreMedico;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getCedulaCliente() {
		return cedulaCliente;
	}

	public void setCedulaCliente(String cedulaCliente) {
		this.cedulaCliente = cedulaCliente;
	}

	public String getGenero() {
		return genero;
	}

	public void setGenero(String genero) {
		this.genero = genero;
	}

	public Date getFechaNacimiento() {
		return fechaNacimiento;
	}

	public void setFechaNacimiento(Date fechaNacimiento) {
		this.fechaNacimiento = fechaNacimiento;
	}

	public String getDiagnostico() {
		return diagnostico;
	}

	public void setDiagnostico(String diagnostico) {
		this.diagnostico = diagnostico;
	}

	public String getEmbarazo() {
		return embarazo;
	}

	public void setEmbarazo(String embarazo) {
		this.embarazo = embarazo;
	}

	public Integer getPeso() {
		return peso;
	}

	public void setPeso(Integer peso) {
		this.peso = peso;
	}

	public Integer getEdadPaciente() {
		return edadPaciente;
	}

	public void setEdadPaciente(Integer edadPaciente) {
		this.edadPaciente = edadPaciente;
	}

	public String getFirmaMedico() {
		return firmaMedico;
	}

	public void setFirmaMedico(String firmaMedico) {
		this.firmaMedico = firmaMedico;
	}

	public String getTratamientoAntibiotico() {
		return tratamientoAntibiotico;
	}

	public void setTratamientoAntibiotico(String tratamientoAntibiotico) {
		this.tratamientoAntibiotico = tratamientoAntibiotico;
	}

	public String getTalla() {
		return talla;
	}

	public void setTalla(String talla) {
		this.talla = talla;
	}

	public String getEspecialidad() {
		return especialidad;
	}

	public void setEspecialidad(String especialidad) {
		this.especialidad = especialidad;
	}

	public String getDiagnostico2() {
		return diagnostico2;
	}

	public void setDiagnostico2(String diagnostico2) {
		this.diagnostico2 = diagnostico2;
	}

	public String getObservaciones() {
		return observaciones;
	}

	public void setObservaciones(String observaciones) {
		this.observaciones = observaciones;
	}

}
