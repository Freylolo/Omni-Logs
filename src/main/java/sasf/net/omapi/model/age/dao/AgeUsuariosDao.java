package sasf.net.omapi.model.age.dao;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import sasf.net.omapi.model.age.AgePerfiles;

public class AgeUsuariosDao implements Serializable {
	private static final long serialVersionUID = 1L;

	private String estado;

	private Date fechaIngreso;

	private AgeUsuariosPKDao id;

	private Integer agePersonAgeLicencCodigo;

	private Long agePersonCodigo;

	private Integer ageSucursAgeLicencCodigo;

	private Integer ageSucursCodigo;

	private Integer ageTipIdCodigo;

	private String apellidos;

	private String archivoFoto;

	private String clave;

	private String codigoExterno;

	private String mailPrincipal;

	private String nombres;

	private String numeroIdentificacion;

	private String primerIngreso;

	private String telefonoCelular;

	private String tipoUsuario;

	private String tipoRegistro;

	private String direccion;

	private String especialidadOmniMedico;

	private Integer ageLocaliCodigo;

	private Integer ageLocaliAgeTipLoCodigo;

	private Integer ageAgeTipLoAgePaisCodigo;

	private String tokenFirebase;

	private Long cliTIpClCodigo;

	private Integer cliTipClAgeLicencCodigo;

	private Integer ageClaCoCodigo;

	private String apellidoMaterno;

	private String apellidoPaterno;

	private String primerNombre;

	private String segundoNombre;

	private String estadoCivil;

	private Date fechaNacimiento;

	private String hcu;

	private String nacionalidad;

	private String genero;

	private String verificado;

	private String tipoUsuarioOmni;

	List<AgePerfiles> agePerfilList;

	public AgeUsuariosDao() {
	}

	public AgeUsuariosDao(String estado, AgeUsuariosPKDao id, Integer agePersonAgeLicencCodigo, Long agePersonCodigo,
			Integer ageSucursAgeLicencCodigo, Integer ageSucursCodigo, Integer ageTipIdCodigo, String apellidos,
			String archivoFoto, String clave, String codigoExterno, String mailPrincipal, String nombres,
			String numeroIdentificacion, String primerIngreso, String telefonoCelular, String tipoUsuario,
			String direccion, Integer ageLocaliCodigo, Integer ageLocaliAgeTipLoCodigo,
			Integer ageAgeTipLoAgePaisCodigo, String tokenFirebase, String especialidadOmniMedico,
			String tipoUsuarioOmni) {
		super();
		this.estado = estado;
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

	public final String getEstado() {
		return estado;
	}

	public final void setEstado(String estado) {
		this.estado = estado;
	}

	public AgeUsuariosPKDao getId() {
		return this.id;
	}

	public void setId(AgeUsuariosPKDao id) {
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

	public Date getFechaIngreso() {
		return fechaIngreso;
	}

	public void setFechaIngreso(Date fechaIngreso) {
		this.fechaIngreso = fechaIngreso;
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