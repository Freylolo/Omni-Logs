package sasf.net.omapi.model.hac;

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
import sasf.net.omapi.utils.EntidadCamposGenerales.CamposGeneralesCreation;
import sasf.net.omapi.utils.EntidadCamposGenerales.CamposGeneralesUpdate;
import sasf.net.omapi.utils.Globales;	

@Cacheable(false)
@Entity
@Table(name="hac_cabeceras_mensajes")
@NamedQuery(name="HacCabeceraMensajes.findAll", query="SELECT h FROM HacCabeceraMensajes h")
public class HacCabeceraMensajes extends EntidadCamposGenerales implements Serializable{
	private static final long serialVersionUID = 1L;
	
	public interface CabeceraMensajesCreation {}

	public interface CabeceraMensajesUpdate {}
	
	@Valid
	@NotNull(groups = {CabeceraMensajesCreation.class, CabeceraMensajesUpdate.class}, message = "El id de cabecera mensajes no puede ser nulo")
	@EmbeddedId
	private HacCabeceraMensajesPK id;
	
	@NotNull(groups ={CabeceraMensajesCreation.class}, message = "El código del colaborador no puede ser nulo")
	@Column(name="hag_colab_codigo",length = 10,nullable = false,updatable = false)
	private Long hagColaboCodigo;
	
	@NotNull(groups = {CabeceraMensajesCreation.class}, message = "El código del colaborador licenciatario no puede ser nulo")
	@Column(name="hag_colab_licenc_codigo",length = 10,nullable = false,updatable = false)
	private Integer hagColaboLicencCodigo;
	
	@NotNull(groups = {CabeceraMensajesCreation.class}, message = "El código del paciente no puede ser nulo")
	@Column(name="hag_pacien_codigo",length = 10,nullable = false,updatable = false)
	private Long hagPacienCodigo;
	
	@NotNull(groups = {CabeceraMensajesCreation.class}, message = "El código del paciente licenciatario no puede ser nulo")
	@Column(name="hag_pacien_licenc_codigo",length = 10,nullable = false,updatable = false)
	private Integer hagPacienLicencCodigo;
	
	
	@NotNull(groups = CabeceraMensajesCreation.class, message = "Fecha no puede ser nulo")
	@Column(name = "fecha", updatable = true, nullable = false)
	private Date fecha;
	
	@NotNull(groups = CabeceraMensajesCreation.class, message = "Hora no puede ser nulo")
	@Column(name = "hora", updatable = true, nullable = false)
	private Date hora;
	
	@Size(max = 2000, message = "Mensaje debe tener máximo 2000 caracteres")
	@NotNull(groups = {CabeceraMensajesCreation.class}, message = "El mensaje no puede ser nulo")
	@NotBlank(groups = {CabeceraMensajesCreation.class}, message = "El mensaje no puede estar en blanco")
	@Column(name = "mensaje", updatable = true, nullable = false,length = 2000)
	private String mensaje;
	
	@Size(max = 1000, message = "Ruta de imagen debe tener máximo 1000 caracteres")
	@Column(name = "ruta_imagen", updatable = true, nullable = true,length = 1000)
	private String rutaImagen;
	
	@Size(max = 1, message = "Estado de mensaje debe tener máximo 1 caracteres")
	@NotNull(groups = {CabeceraMensajesCreation.class}, message = "El estado del mensaje no puede ser nulo")
	@NotBlank(groups = {CabeceraMensajesCreation.class}, message = "El estado del mensaje no puede estar en blanco")
	@Pattern(groups = { CamposGeneralesCreation.class,
			CamposGeneralesUpdate.class }, regexp = "["+Globales.ENVIADO+Globales.LEIDO+"]", message = "El estado del mensaje debe ser E(enviado) o L(leído)")
	@Column(name = "estado_mensaje", updatable = true, nullable = false,length = 1)
	private String estadoMensaje;
	
	@Column(name = "fecha_leido", updatable = true, nullable = true)
	private Date fechaLeido;
	
	@Column(name = "hora_leido", updatable = true, nullable = true)
	private Date horaLeido;
	
	@Size(max = 1, message = "Enviado por debe tener máximo 1 caracteres")
	@NotNull(groups = {CabeceraMensajesCreation.class}, message = "Enviado por no puede ser nulo")
	@NotBlank(groups = {CabeceraMensajesCreation.class}, message = "Enviado por no puede estar en blanco")
	@Pattern(groups = { CamposGeneralesCreation.class,
			CamposGeneralesUpdate.class }, regexp = "["+Globales.ENVIADO_POR_COLABORADOR+Globales.ENVIADO_POR_PACIENTE+"]", message = "Enviado por debe ser "+ Globales.ENVIADO_POR_COLABORADOR+"(Colaborador) o "+Globales.ENVIADO_POR_PACIENTE+"(Paciente)")
	@Column(name = "enviado_por", updatable = true, nullable = false,length = 1)
	private String enviadoPor;
	
	@Transient
	private String nombrePaciente;
	
	@Transient
	private String cedulaPaciente;
	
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

	public HacCabeceraMensajes() {
		super();
	}

	public HacCabeceraMensajes(@Valid @NotNull(groups = { CabeceraMensajesCreation.class,
			CabeceraMensajesUpdate.class }, message = "El id de cabecera mensajes no puede ser nulo") HacCabeceraMensajesPK id,
			@NotNull(groups = CabeceraMensajesCreation.class, message = "El código del colaborador no puede ser nulo") Long hagColaboCodigo,
			@NotNull(groups = CabeceraMensajesCreation.class, message = "El código del colaborador licenciatario no puede ser nulo") Integer hagColaboLicencCodigo,
			@NotNull(groups = CabeceraMensajesCreation.class, message = "El código del paciente no puede ser nulo") Long hagPacienCodigo,
			@NotNull(groups = CabeceraMensajesCreation.class, message = "El código del paciente licenciatario no puede ser nulo") Integer hagPacienLicencCodigo,
			@NotNull(groups = CabeceraMensajesCreation.class, message = "Fecha no puede ser nulo") Date fecha,
			@NotNull(groups = CabeceraMensajesCreation.class, message = "Hora no puede ser nulo") Date hora,
			@Size(max = 2000, message = "Mensaje debe tener máximo 2000 caracteres") @NotNull(groups = CabeceraMensajesCreation.class, message = "El mensaje no puede ser nulo") @NotBlank(groups = CabeceraMensajesCreation.class, message = "El mensaje no puede estar en blanco") String mensaje,
			@Size(max = 1000, message = "Ruta de imagen debe tener máximo 1000 caracteres") String rutaImagen,
			@Size(max = 1, message = "Estado de mensaje debe tener máximo 1 caracteres") @NotNull(groups = CabeceraMensajesCreation.class, message = "El estado del mensaje no puede ser nulo") @NotBlank(groups = CabeceraMensajesCreation.class, message = "El estado del mensaje no puede estar en blanco") @Pattern(groups = {
					CamposGeneralesCreation.class,
					CamposGeneralesUpdate.class }, regexp = "[EL]", message = "El estado del mensaje debe ser E(enviado) o L(leído)") String estadoMensaje,
			Date fechaLeido, Date horaLeido,
			@Size(max = 1, message = "Enviado por debe tener máximo 1 caracteres") @NotNull(groups = CabeceraMensajesCreation.class, message = "Enviado por no puede ser nulo") @NotBlank(groups = CabeceraMensajesCreation.class, message = "Enviado por no puede estar en blanco") @Pattern(groups = {
					CamposGeneralesCreation.class,
					CamposGeneralesUpdate.class }, regexp = "[CP]", message = "Enviado por debe ser C(Colaborador) o P(Paciente)") String enviadoPor) {
		super();
		this.id = id;
		this.hagColaboCodigo = hagColaboCodigo;
		this.hagColaboLicencCodigo = hagColaboLicencCodigo;
		this.hagPacienCodigo = hagPacienCodigo;
		this.hagPacienLicencCodigo = hagPacienLicencCodigo;
		this.fecha = fecha;
		this.hora = hora;
		this.mensaje = mensaje;
		this.rutaImagen = rutaImagen;
		this.estadoMensaje = estadoMensaje;
		this.fechaLeido = fechaLeido;
		this.horaLeido = horaLeido;
		this.enviadoPor = enviadoPor;
	}

	public HacCabeceraMensajesPK getId() {
		return id;
	}

	public void setId(HacCabeceraMensajesPK id) {
		this.id = id;
	}

	public Long getHagColaboCodigo() {
		return hagColaboCodigo;
	}

	public void setHagColaboCodigo(Long hagColaboCodigo) {
		this.hagColaboCodigo = hagColaboCodigo;
	}

	public Integer getHagColaboLicencCodigo() {
		return hagColaboLicencCodigo;
	}

	public void setHagColaboLicencCodigo(Integer hagColaboLicencCodigo) {
		this.hagColaboLicencCodigo = hagColaboLicencCodigo;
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

	public String getMensaje() {
		return mensaje;
	}

	public void setMensaje(String mensaje) {
		this.mensaje = mensaje;
	}

	public String getRutaImagen() {
		return rutaImagen;
	}

	public void setRutaImagen(String rutaImagen) {
		this.rutaImagen = rutaImagen;
	}

	public String getEstadoMensaje() {
		return estadoMensaje;
	}

	public void setEstadoMensaje(String estadoMensaje) {
		this.estadoMensaje = estadoMensaje;
	}

	public Date getFechaLeido() {
		return fechaLeido;
	}

	public void setFechaLeido(Date fechaLeido) {
		this.fechaLeido = fechaLeido;
	}

	public Date getHoraLeido() {
		return horaLeido;
	}

	public void setHoraLeido(Date horaLeido) {
		this.horaLeido = horaLeido;
	}

	public String getEnviadoPor() {
		return enviadoPor;
	}

	public void setEnviadoPor(String enviadoPor) {
		this.enviadoPor = enviadoPor;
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
	
	
	

}
