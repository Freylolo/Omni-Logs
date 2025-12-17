package sasf.net.omapi.model.age;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import sasf.net.omapi.utils.EntidadCamposGenerales;
import sasf.net.omapi.utils.Globales;

import java.util.Date;
import java.util.List;


/**
 * The persistent class for the age_usuarios database table.
 * 
 */
@Cacheable(false)
@Entity
@Table(name="age_usuarios")
@NamedQuery(name="AgeUsuarios.findAll", query="SELECT a FROM AgeUsuarios a")
public class AgeUsuarios extends EntidadCamposGenerales implements Serializable {
	private static final long serialVersionUID = 1L;

	public interface UsuarioCreation {
	}

	public interface UsuarioUpdate {
	}
	
	@Valid
	@NotNull(groups = UsuarioUpdate.class, message = "El código del usuario no puede ser nulo")
	@EmbeddedId
	private AgeUsuariosPK id;

	//@NotNull(groups = UsuarioCreation.class, message = "La persona no puede ser nula")
	//@Min(groups = UsuarioCreation.class, value = 1, message = "El código de la persona debe ser mayor a 0")
	@Column(name="age_person_age_licenc_codigo")
	private Integer agePersonAgeLicencCodigo;

	//@NotNull(groups = UsuarioCreation.class, message = "La persona no puede ser nula")
	//@Min(groups = {UsuarioCreation.class/*,UsuarioUpdate.class*/}, value = 1, message = "El código de la persona debe ser mayor a 0")
	@Column(name="age_person_codigo",updatable = false)
	private Long agePersonCodigo;

	@NotNull(groups = UsuarioCreation.class, message = "La sucursal no puede ser nula")
	@Min(groups = {UsuarioCreation.class/*,UsuarioUpdate.class*/}, value = 1, message = "El código de la sucursal debe ser mayor a 0")
	@Column(name="age_sucurs_age_licenc_codigo",updatable = false)
	private Integer ageSucursAgeLicencCodigo;

	@NotNull(groups = UsuarioCreation.class, message = "La sucursal no puede ser nula")
	@Min(groups = UsuarioCreation.class, value = 1, message = "El código de la sucursal debe ser mayor a 0")
	@Column(name="age_sucurs_codigo")
	private Integer ageSucursCodigo;

	@NotNull(groups = UsuarioCreation.class, message = "El tipo de identificación no puede ser nulo")
	@Min(groups = UsuarioCreation.class, value = 1, message = "El código del tipo de identificación debe ser mayor a 0")
	@Column(name="age_tip_id_codigo")
	private Integer ageTipIdCodigo;

	@NotNull(groups = UsuarioCreation.class, message = "El apellido no puede ser nulo")
	@NotBlank(groups = {UsuarioCreation.class/*, UsuarioUpdate.class*/}, message = "El apellido no puede ser nulo")
	private String apellidos;

	@Column(name="archivo_foto")
	private String archivoFoto;

	@NotNull(groups = UsuarioCreation.class, message = "La clave no puede ser nula")
	@NotBlank(groups = {UsuarioCreation.class/*, UsuarioUpdate.class*/}, message = "La clave no puede ser nula")
	private String clave;

	@NotNull(groups = UsuarioCreation.class, message = "El usuario no puede ser nulo")
	@NotBlank(groups = {UsuarioCreation.class/*, UsuarioUpdate.class*/}, message = "El usuario no puede ser nulo")
	@Column(name="codigo_externo")
	private String codigoExterno;

	@NotNull(groups = UsuarioCreation.class, message = "El mail principal no puede ser nulo")
	@Pattern(groups = {UsuarioCreation.class, UsuarioUpdate.class}, 
			 regexp = "^[a-zA-Z0-9_!#$%&’*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$", 
			 message = "Formato incorrecto del mail principal")
	@Column(name="mail_principal")
	private String mailPrincipal;

	@NotNull(groups = UsuarioCreation.class, message = "El nombre no puede ser nulo")
	@NotBlank(groups = {UsuarioCreation.class/*, UsuarioUpdate.class*/}, message = "El nombre no puede ser nulo")
	private String nombres;

	@NotNull(groups = UsuarioCreation.class, message = "El número identificación no puede ser nulo")
	@NotBlank(groups = {UsuarioCreation.class/*, UsuarioUpdate.class*/}, message = "El número identificación no puede ser nulo")
	@Column(name="numero_identificacion")
	private String numeroIdentificacion;

	@Pattern(groups = {UsuarioCreation.class, UsuarioUpdate.class}, regexp = "["+Globales.SI+Globales.NO+"]", message = "El campo primer ingreso debe ser S o N")
	@Column(name="primer_ingreso")
	private String primerIngreso;

	@NotNull(groups = UsuarioCreation.class, message = "El teléfono celular no puede ser nulo")
	@NotBlank(groups = {UsuarioCreation.class/*, UsuarioUpdate.class*/}, message = "El teléfono celular no puede ser nulo")
	@Column(name="telefono_celular")
	private String telefonoCelular;

	@NotNull(groups = UsuarioCreation.class, message = "El tipo usuario no puede ser nula")
	@Pattern(groups = {UsuarioCreation.class, UsuarioUpdate.class}, regexp = "["+Globales.TIPO_I+Globales.TIPO_E+"]", message = "El tipo usuario debe ser I o E")
	@Column(name="tipo_usuario")
	private String tipoUsuario;
	
	@Pattern(groups = {UsuarioCreation.class, UsuarioUpdate.class}, regexp = "["+Globales.USUARIO_TIPO_REGISTRO_FACEBOOK+Globales.USUARIO_TIPO_REGISTRO_GMAIL+Globales.USUARIO_TIPO_REGISTRO_NORMAL+Globales.USUARIO_TIPO_REGISTRO_A+"]", message = "El tipo de registro puede ser "+Globales.USUARIO_TIPO_REGISTRO_FACEBOOK+" (facebook), "+Globales.USUARIO_TIPO_REGISTRO_GMAIL+" (gmail), "+Globales.USUARIO_TIPO_REGISTRO_NORMAL+" (normal) o "+Globales.USUARIO_TIPO_REGISTRO_A)
	@Column(name="tipo_registro",length = 1)
	private String tipoRegistro;
	
	@Transient
	private String direccion;
	@Transient
	private String especialidadOmniMedico;
	@Transient
	private Integer ageLocaliCodigo;
	@Transient
	private Integer ageLocaliAgeTipLoCodigo;
	@Transient
	private Integer ageAgeTipLoAgePaisCodigo;
	
	@Column(name="token_firebase",length = 500)
	private String tokenFirebase;
	
	@Transient
	private Long cliTIpClCodigo;
	
	@Transient
	private Integer cliTipClAgeLicencCodigo;
	
	@Transient
	private Integer ageClaCoCodigo;
	
	
	@Transient
	private String	apellidoMaterno;
	@Transient
	private String apellidoPaterno;
	@Transient
	private String primerNombre;
	@Transient
	private String segundoNombre;
	@Transient
	private String estadoCivil;
	@Transient
	private Date fechaNacimiento;
	@Transient
	private String hcu;
	@Transient
	private String nacionalidad;
	@Transient
	private String genero;
	@Transient
	private String verificado;
	@Transient
	private String tipoUsuarioOmni;
	
	@Transient 
	List<AgePerfiles> agePerfilList;
	
	@PrePersist
	void preInsert() {
		this.fechaIngreso = new Date();
		this.fechaEstado = new Date();
		this.primerIngreso = "S";
		
		if(this.tipoRegistro==null) {
			this.tipoRegistro= "R";
		}
		
	}
	
	@PreUpdate
	void preUpdate() {
		this.fechaModificacion = new Date();
		if(this.estado != null){
			this.fechaEstado = new Date();
		}
	}
	
	public AgeUsuarios() {
	}

	
	

	public AgeUsuarios(
			@Valid @NotNull(groups = UsuarioUpdate.class, message = "El código del usuario no puede ser nulo") AgeUsuariosPK id,
			/*@NotNull(groups = UsuarioCreation.class, message = "La persona no puede ser nula") @Min(groups = UsuarioCreation.class, value = 1, message = "El código de la persona debe ser mayor a 0") */Integer agePersonAgeLicencCodigo,
			/*@NotNull(groups = UsuarioCreation.class, message = "La persona no puede ser nula") @Min(groups = {
					UsuarioCreation.class,
					UsuarioUpdate.class }, value = 1, message = "El código de la persona debe ser mayor a 0") */Long agePersonCodigo,
			@NotNull(groups = UsuarioCreation.class, message = "La sucursal no puede ser nula") @Min(groups = {
					UsuarioCreation.class,
					UsuarioUpdate.class }, value = 1, message = "El código de la sucursal debe ser mayor a 0") Integer ageSucursAgeLicencCodigo,
			@NotNull(groups = UsuarioCreation.class, message = "La sucursal no puede ser nula") @Min(groups = UsuarioCreation.class, value = 1, message = "El código de la sucursal debe ser mayor a 0") Integer ageSucursCodigo,
			@NotNull(groups = UsuarioCreation.class, message = "El tipo de identificación no puede ser nulo") @Min(groups = UsuarioCreation.class, value = 1, message = "El código del tipo de identificación debe ser mayor a 0") Integer ageTipIdCodigo,
			@NotNull(groups = UsuarioCreation.class, message = "El apellido no puede ser nulo") @NotBlank(groups = {
					UsuarioCreation.class,
					UsuarioUpdate.class }, message = "El apellido no puede ser nulo") String apellidos,
			String archivoFoto,
			@NotNull(groups = UsuarioCreation.class, message = "La clave no puede ser nula") @NotBlank(groups = {
					UsuarioCreation.class/*, UsuarioUpdate.class */}, message = "La clave no puede ser nula") String clave,
			@NotNull(groups = UsuarioCreation.class, message = "El usuario no puede ser nulo") @NotBlank(groups = {
					UsuarioCreation.class/*,
					UsuarioUpdate.class*/ }, message = "El usuario no puede ser nulo") String codigoExterno,
			@NotNull(groups = UsuarioCreation.class, message = "El mail principal no puede ser nulo") @Pattern(groups = {
					UsuarioCreation.class,
					UsuarioUpdate.class }, regexp = "^[a-zA-Z0-9_!#$%&’*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$", message = "Formato incorrecto del mail principal") String mailPrincipal,
			@NotNull(groups = UsuarioCreation.class, message = "El nombre no puede ser nulo") @NotBlank(groups = {
					UsuarioCreation.class,
					UsuarioUpdate.class }, message = "El nombre no puede ser nulo") String nombres,
			@NotNull(groups = UsuarioCreation.class, message = "El número identificación no puede ser nulo") @NotBlank(groups = {
					UsuarioCreation.class,
					UsuarioUpdate.class }, message = "El número identificación no puede ser nulo") String numeroIdentificacion,
			@Pattern(groups = { UsuarioCreation.class,
					UsuarioUpdate.class }, regexp = "[SN]", message = "El campo primer ingreso debe ser S o N") String primerIngreso,
			@NotNull(groups = UsuarioCreation.class, message = "El teléfono celular no puede ser nulo") @NotBlank(groups = {
					UsuarioCreation.class,
					UsuarioUpdate.class }, message = "El teléfono celular no puede ser nulo") String telefonoCelular,
			@NotNull(groups = UsuarioCreation.class, message = "El tipo usuario no puede ser nula") @Pattern(groups = {
					UsuarioCreation.class,
					UsuarioUpdate.class }, regexp = "[IE]", message = "El tipo usuario debe ser I o E") String tipoUsuario,
			String direccion, Integer ageLocaliCodigo, Integer ageLocaliAgeTipLoCodigo,
			Integer ageAgeTipLoAgePaisCodigo, String tokenFirebase, String especialidadOmniMedico, String tipoUsuarioOmni) {
		super();
		this.id = id;
		this.agePersonAgeLicencCodigo = agePersonAgeLicencCodigo;
		this.agePersonCodigo = agePersonCodigo;
		this.ageSucursAgeLicencCodigo = ageSucursAgeLicencCodigo;
		this.ageSucursCodigo = ageSucursCodigo;
		this.ageTipIdCodigo = ageTipIdCodigo;
		this.apellidos = apellidos;
		this.archivoFoto = archivoFoto;
		this.clave = clave;
		this.codigoExterno = codigoExterno;
		this.mailPrincipal = mailPrincipal;
		this.nombres = nombres;
		this.numeroIdentificacion = numeroIdentificacion;
		this.primerIngreso = primerIngreso;
		this.telefonoCelular = telefonoCelular;
		this.tipoUsuario = tipoUsuario;
		this.direccion = direccion;
		this.ageLocaliCodigo = ageLocaliCodigo;
		this.ageLocaliAgeTipLoCodigo = ageLocaliAgeTipLoCodigo;
		this.ageAgeTipLoAgePaisCodigo = ageAgeTipLoAgePaisCodigo;
		this.tokenFirebase = tokenFirebase;
		this.especialidadOmniMedico = especialidadOmniMedico;
		this.tipoUsuarioOmni = tipoUsuarioOmni;
	}

	public AgeUsuariosPK getId() {
		return this.id;
	}

	public void setId(AgeUsuariosPK id) {
		this.id = id;
	}

	public Integer getAgePersonAgeLicencCodigo() {
		return this.agePersonAgeLicencCodigo;
	}

	public void setAgePersonAgeLicencCodigo(Integer agePersonAgeLicencCodigo) {
		this.agePersonAgeLicencCodigo = agePersonAgeLicencCodigo;
	}

	public Long getAgePersonCodigo() {
		return this.agePersonCodigo;
	}

	public void setAgePersonCodigo(Long agePersonCodigo) {
		this.agePersonCodigo = agePersonCodigo;
	}

	public Integer getAgeSucursAgeLicencCodigo() {
		return this.ageSucursAgeLicencCodigo;
	}

	public void setAgeSucursAgeLicencCodigo(Integer ageSucursAgeLicencCodigo) {
		this.ageSucursAgeLicencCodigo = ageSucursAgeLicencCodigo;
	}

	public Integer getAgeSucursCodigo() {
		return this.ageSucursCodigo;
	}

	public void setAgeSucursCodigo(Integer ageSucursCodigo) {
		this.ageSucursCodigo = ageSucursCodigo;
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

	public String getArchivoFoto() {
		return this.archivoFoto;
	}

	public void setArchivoFoto(String archivoFoto) {
		this.archivoFoto = archivoFoto;
	}

	public String getClave() {
		return this.clave;
	}

	public void setClave(String clave) {
		this.clave = clave;
	}

	public String getCodigoExterno() {
		return this.codigoExterno;
	}

	public void setCodigoExterno(String codigoExterno) {
		this.codigoExterno = codigoExterno;
	}

	public String getMailPrincipal() {
		return this.mailPrincipal;
	}

	public void setMailPrincipal(String mailPrincipal) {
		this.mailPrincipal = mailPrincipal;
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

	public String getPrimerIngreso() {
		return this.primerIngreso;
	}

	public void setPrimerIngreso(String primerIngreso) {
		this.primerIngreso = primerIngreso;
	}

	public String getTelefonoCelular() {
		return this.telefonoCelular;
	}

	public void setTelefonoCelular(String telefonoCelular) {
		this.telefonoCelular = telefonoCelular;
	}

	public String getTipoUsuario() {
		return this.tipoUsuario;
	}

	public void setTipoUsuario(String tipoUsuario) {
		this.tipoUsuario = tipoUsuario;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public Integer getAgeLocaliCodigo() {
		return ageLocaliCodigo;
	}

	public void setAgeLocaliCodigo(Integer ageLocaliCodigo) {
		this.ageLocaliCodigo = ageLocaliCodigo;
	}

	public Integer getAgeLocaliAgeTipLoCodigo() {
		return ageLocaliAgeTipLoCodigo;
	}

	public void setAgeLocaliAgeTipLoCodigo(Integer ageLocaliAgeTipLoCodigo) {
		this.ageLocaliAgeTipLoCodigo = ageLocaliAgeTipLoCodigo;
	}

	public Integer getAgeAgeTipLoAgePaisCodigo() {
		return ageAgeTipLoAgePaisCodigo;
	}

	public void setAgeAgeTipLoAgePaisCodigo(Integer ageAgeTipLoAgePaisCodigo) {
		this.ageAgeTipLoAgePaisCodigo = ageAgeTipLoAgePaisCodigo;
	}

	public String getTokenFirebase() {
		return tokenFirebase;
	}

	public void setTokenFirebase(String tokenFirebase) {
		this.tokenFirebase = tokenFirebase;
	}
	

	public String getTipoRegistro() {
		return tipoRegistro;
	}

	public void setTipoRegistro(String tipoRegistro) {
		this.tipoRegistro = tipoRegistro;
	}

	
	public Long getCliTIpClCodigo() {
		return cliTIpClCodigo;
	}

	public void setCliTIpClCodigo(Long cliTIpClCodigo) {
		this.cliTIpClCodigo = cliTIpClCodigo;
	}

	public Integer getCliTipClAgeLicencCodigo() {
		return cliTipClAgeLicencCodigo;
	}

	public void setCliTipClAgeLicencCodigo(Integer cliTipClAgeLicencCodigo) {
		this.cliTipClAgeLicencCodigo = cliTipClAgeLicencCodigo;
	}
	
	

	public Integer getAgeClaCoCodigo() {
		return ageClaCoCodigo;
	}

	public void setAgeClaCoCodigo(Integer ageClaCoCodigo) {
		this.ageClaCoCodigo = ageClaCoCodigo;
	}

	
	
	public String getApellidoMaterno() {
		return apellidoMaterno;
	}

	public void setApellidoMaterno(String apellidoMaterno) {
		this.apellidoMaterno = apellidoMaterno;
	}

	public String getApellidoPaterno() {
		return apellidoPaterno;
	}

	public void setApellidoPaterno(String apellidoPaterno) {
		this.apellidoPaterno = apellidoPaterno;
	}

	public String getPrimerNombre() {
		return primerNombre;
	}

	public void setPrimerNombre(String primerNombre) {
		this.primerNombre = primerNombre;
	}

	public String getSegundoNombre() {
		return segundoNombre;
	}

	public void setSegundoNombre(String segundoNombre) {
		this.segundoNombre = segundoNombre;
	}

	public String getEstadoCivil() {
		return estadoCivil;
	}

	public void setEstadoCivil(String estadoCivil) {
		this.estadoCivil = estadoCivil;
	}

	public Date getFechaNacimiento() {
		return fechaNacimiento;
	}

	public void setFechaNacimiento(Date fechaNacimiento) {
		this.fechaNacimiento = fechaNacimiento;
	}

	public String getHcu() {
		return hcu;
	}

	public void setHcu(String hcu) {
		this.hcu = hcu;
	}

	public String getNacionalidad() {
		return nacionalidad;
	}

	public void setNacionalidad(String nacionalidad) {
		this.nacionalidad = nacionalidad;
	}

	public String getGenero() {
		return genero;
	}

	public void setGenero(String genero) {
		this.genero = genero;
	}
	
	
	public String getVerificado() {
		return verificado;
	}

	public void setVerificado(String verificado) {
		this.verificado = verificado;
	}
	
	
	
	public List<AgePerfiles> getAgePerfilList() {
		return agePerfilList;
	}

	public void setAgePerfilList(List<AgePerfiles> agePerfilList) {
		this.agePerfilList = agePerfilList;
	}

	public String getEspecialidadOmniMedico() {
		return especialidadOmniMedico;
	}

	public void setEspecialidadOmniMedico(String especialidadOmniMedico) {
		this.especialidadOmniMedico = especialidadOmniMedico;
	}

	public String getTipoUsuarioOmni() {
		return tipoUsuarioOmni;
	}

	public void setTipoUsuarioOmni(String tipoUsuarioOmni) {
		this.tipoUsuarioOmni = tipoUsuarioOmni;
	}

	@Override
	public String toString() {
		return "AgeUsuarios [id=" + id + ", agePersonAgeLicencCodigo=" + agePersonAgeLicencCodigo + ", agePersonCodigo="
				+ agePersonCodigo + ", ageSucursAgeLicencCodigo=" + ageSucursAgeLicencCodigo + ", ageSucursCodigo="
				+ ageSucursCodigo + ", ageTipIdCodigo=" + ageTipIdCodigo + ", apellidos=" + apellidos + ", archivoFoto="
				+ archivoFoto + ", clave=" + clave + ", codigoExterno=" + codigoExterno + ", mailPrincipal="
				+ mailPrincipal + ", nombres=" + nombres + ", numeroIdentificacion=" + numeroIdentificacion
				+ ", primerIngreso=" + primerIngreso + ", telefonoCelular=" + telefonoCelular + ", tipoUsuario="
				+ tipoUsuario + ", direccion=" + direccion + ", ageLocaliCodigo=" + ageLocaliCodigo
				+ ", ageLocaliAgeTipLoCodigo=" + ageLocaliAgeTipLoCodigo + ", ageAgeTipLoAgePaisCodigo="
				+ ageAgeTipLoAgePaisCodigo + ", tokenFirebase=" + tokenFirebase + "]";
	}
	
	
	
	
	
}