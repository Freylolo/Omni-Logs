package sasf.net.omapi.model.age;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import sasf.net.omapi.utils.EntidadCamposGenerales;

import java.util.Date;


/**
 * The persistent class for the age_personas database table.
 * 
 */
@Cacheable(false)
@Entity
@Table(name="age_personas")
@NamedQuery(name="AgePersonas.findAll", query="SELECT a FROM AgePersonas a")
public class AgePersonas extends EntidadCamposGenerales implements Serializable {
	private static final long serialVersionUID = 1L;

	public interface PersonaCreation {
	}

	public interface PersonaUpdate {
	}
	
	@Valid
	@NotNull(groups = {PersonaCreation.class, PersonaUpdate.class}, message = "El código de la persona no puede ser nulo")
	@EmbeddedId
	private AgePersonasPK id;

	@Column(name="age_age_tip_lo_age_pais_codigo")
	private Integer ageAgeTipLoAgePaisCodigo;

	@Column(name="age_locali_age_tip_lo_codigo")
	private Integer ageLocaliAgeTipLoCodigo;

	@Column(name="age_locali_codigo")
	private Integer ageLocaliCodigo;

	@NotNull(groups = PersonaCreation.class, message = "El tipo identificación no puede ser nulo")
	@Min(groups = {PersonaCreation.class/*, PersonaUpdate.class*/}, value = 1, message = "El tipo identificación debe ser mayor a 0")
	@Column(name="age_tip_id_codigo")
	private Integer ageTipIdCodigo;
	
	@NotNull(groups = PersonaCreation.class, message = "El apellido no puede ser nulo")
	@NotBlank(groups = {PersonaCreation.class/*, PersonaUpdate.class*/}, message = "El apellido no puede ser nulo")
	private String apellidos;

	@NotNull(groups = PersonaCreation.class, message = "El correo electrónico no puede ser nulo")
	@NotBlank(groups = {PersonaCreation.class/*, PersonaUpdate.class*/}, message = "El correo electrónico no puede ser nulo")
	@Column(name="correo_electronico")
	private String correoElectronico;

	@NotBlank(groups = {PersonaCreation.class/*, PersonaUpdate.class*/}, message = "La dirección principal no puede ser nula")
	@Column(name="direccion_principal")
	private String direccionPrincipal;

	@Column(name="estado_civil")
	@Size(min = 1, max = 1, groups = PersonaCreation.class, message = "El estado civil debe contener exactamente un carácter. [S, C, D, V]")
	private String estadoCivil;

	@Column(name="fecha_nacimiento")
	private Date fechaNacimiento;

	@Column(name="nombre_comercial")
	private String nombreComercial;

	@NotNull(groups = PersonaCreation.class, message = "El nombre no puede ser nulo")
	@NotBlank(groups = {PersonaCreation.class/*, PersonaUpdate.class*/}, message = "El nombre no puede ser nulo")
	private String nombres;

	@NotNull(groups = PersonaCreation.class, message = "El número identificación no puede ser nulo")
	@NotBlank(groups = {PersonaCreation.class/*, PersonaUpdate.class*/}, message = "El número identificación no puede ser nulo")
	@Column(name="numero_identificacion")
	private String numeroIdentificacion;

	@Column(name="razon_social")
	private String razonSocial;

	@Size(min = 1, max = 1, groups = PersonaCreation.class, message = "El sexo debe contener exactamente un carácter. [M, F]")
	private String sexo;

	@Column(name="telefono_celular_1")
	private String telefonoCelular1;

	@Column(name="telefono_celular_2")
	private String telefonoCelular2;

	@Column(name="telefono_principal")
	private String telefonoPrincipal;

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

	public AgePersonas() {
	}

	public AgePersonasPK getId() {
		return this.id;
	}

	public void setId(AgePersonasPK id) {
		this.id = id;
	}

	public Integer getAgeAgeTipLoAgePaisCodigo() {
		return this.ageAgeTipLoAgePaisCodigo;
	}

	public void setAgeAgeTipLoAgePaisCodigo(Integer ageAgeTipLoAgePaisCodigo) {
		this.ageAgeTipLoAgePaisCodigo = ageAgeTipLoAgePaisCodigo;
	}

	public Integer getAgeLocaliAgeTipLoCodigo() {
		return this.ageLocaliAgeTipLoCodigo;
	}

	public void setAgeLocaliAgeTipLoCodigo(Integer ageLocaliAgeTipLoCodigo) {
		this.ageLocaliAgeTipLoCodigo = ageLocaliAgeTipLoCodigo;
	}

	public Integer getAgeLocaliCodigo() {
		return this.ageLocaliCodigo;
	}

	public void setAgeLocaliCodigo(Integer ageLocaliCodigo) {
		this.ageLocaliCodigo = ageLocaliCodigo;
	}

	public Integer getAgeTipIdCodigo() {
		return this.ageTipIdCodigo;
	}

	public void setAgeTipIdCodigo(Integer ageTipIdCodigo) {
		this.ageTipIdCodigo = ageTipIdCodigo;
	}

	public String getApellidos() {
		return this.apellidos;
	}

	public void setApellidos(String apellidos) {
		this.apellidos = apellidos;
	}

	public String getCorreoElectronico() {
		return this.correoElectronico;
	}

	public void setCorreoElectronico(String correoElectronico) {
		this.correoElectronico = correoElectronico;
	}

	public String getDireccionPrincipal() {
		return this.direccionPrincipal;
	}

	public void setDireccionPrincipal(String direccionPrincipal) {
		this.direccionPrincipal = direccionPrincipal;
	}

	public String getEstado() {
		return this.estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public String getEstadoCivil() {
		return this.estadoCivil;
	}

	public void setEstadoCivil(String estadoCivil) {
		this.estadoCivil = estadoCivil;
	}

	public Date getFechaEstado() {
		return this.fechaEstado;
	}

	public void setFechaEstado(Date fechaEstado) {
		this.fechaEstado = fechaEstado;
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

	public Date getFechaNacimiento() {
		return this.fechaNacimiento;
	}

	public void setFechaNacimiento(Date fechaNacimiento) {
		this.fechaNacimiento = fechaNacimiento;
	}

	public String getNombreComercial() {
		return this.nombreComercial;
	}

	public void setNombreComercial(String nombreComercial) {
		this.nombreComercial = nombreComercial;
	}

	public String getNombres() {
		return this.nombres;
	}

	public void setNombres(String nombres) {
		this.nombres = nombres;
	}

	public String getNumeroIdentificacion() {
		return this.numeroIdentificacion;
	}

	public void setNumeroIdentificacion(String numeroIdentificacion) {
		this.numeroIdentificacion = numeroIdentificacion;
	}

	public String getObservacionEstado() {
		return this.observacionEstado;
	}

	public void setObservacionEstado(String observacionEstado) {
		this.observacionEstado = observacionEstado;
	}

	public String getRazonSocial() {
		return this.razonSocial;
	}

	public void setRazonSocial(String razonSocial) {
		this.razonSocial = razonSocial;
	}

	public String getSexo() {
		return this.sexo;
	}

	public void setSexo(String sexo) {
		this.sexo = sexo;
	}

	public String getTelefonoCelular1() {
		return this.telefonoCelular1;
	}

	public void setTelefonoCelular1(String telefonoCelular1) {
		this.telefonoCelular1 = telefonoCelular1;
	}

	public String getTelefonoCelular2() {
		return this.telefonoCelular2;
	}

	public void setTelefonoCelular2(String telefonoCelular2) {
		this.telefonoCelular2 = telefonoCelular2;
	}

	public String getTelefonoPrincipal() {
		return this.telefonoPrincipal;
	}

	public void setTelefonoPrincipal(String telefonoPrincipal) {
		this.telefonoPrincipal = telefonoPrincipal;
	}

	public String getUbicacionIngreso() {
		return this.ubicacionIngreso;
	}

	public void setUbicacionIngreso(String ubicacionIngreso) {
		this.ubicacionIngreso = ubicacionIngreso;
	}

	public String getUbicacionModificacion() {
		return this.ubicacionModificacion;
	}

	public void setUbicacionModificacion(String ubicacionModificacion) {
		this.ubicacionModificacion = ubicacionModificacion;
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

}