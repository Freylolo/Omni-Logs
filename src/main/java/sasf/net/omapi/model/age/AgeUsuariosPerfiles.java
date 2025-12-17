package sasf.net.omapi.model.age;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;


import sasf.net.omapi.utils.EntidadCamposGenerales;

import java.util.Date;


/**
 * The persistent class for the age_usuarios_perfiles database table.
 * 
 */
@Cacheable(false)
@Entity
@Table(name="age_usuarios_perfiles")
@NamedQuery(name="AgeUsuariosPerfiles.findAll", query="SELECT a FROM AgeUsuariosPerfiles a")
public class AgeUsuariosPerfiles extends EntidadCamposGenerales implements Serializable {
	private static final long serialVersionUID = 1L;

	public interface UsuarioPerfilCreation {
	}

	public interface UsuarioPerfilUpdate {
	}
	
	@Valid
	@NotNull(groups = UsuarioPerfilUpdate.class, message = "El código del usuario perfil no puede ser nulo")
	@EmbeddedId
	private AgeUsuariosPerfilesPK id;

	@NotNull(groups = UsuarioPerfilCreation.class, message = "El licenciatario del perfil no puede ser nulo")
	@Min(groups = {UsuarioPerfilCreation.class, UsuarioPerfilUpdate.class}, value = 1, message = "El código del licenciatario del perfil debe ser mayor a 0")
	@Column(name="age_perfil_age_licenc_codigo", insertable = false, updatable = false)
	private Integer agePerfilAgeLicencCodigo;

	@NotNull(groups = UsuarioPerfilCreation.class, message = "El perfil no puede ser nulo")
	@Min(groups = {UsuarioPerfilCreation.class, UsuarioPerfilUpdate.class}, value = 1, message = "El código del perfil debe ser mayor a 0")
	@Column(name="age_perfil_codigo", insertable = false, updatable = false)
	private Long agePerfilCodigo;
	
	@NotNull(groups = UsuarioPerfilCreation.class, message = "El perfil no puede ser nulo")
	@Min(groups = {UsuarioPerfilCreation.class, UsuarioPerfilUpdate.class}, value = 1, message = "El código del perfil debe ser mayor a 0")
	@Column(name="age_usuari_codigo", insertable = false, updatable = false)
	private Long ageUsuariCodigo;

	@NotNull(groups = UsuarioPerfilCreation.class, message = "La fecha desde no puede ser nula")
	@Column(name="fecha_desde")
	private Date fechaDesde;

	@Column(name="fecha_hasta")
	private Date fechaHasta;
	
	@JoinColumns({
        @JoinColumn(name = "AGE_USUARI_CODIGO", referencedColumnName = "CODIGO", insertable = false, updatable = false),
        @JoinColumn(name = "AGE_USUARI_AGE_LICENC_CODIGO", referencedColumnName = "AGE_LICENC_CODIGO", insertable = false, updatable = false)})
    @ManyToOne(optional = false)
    private AgeUsuarios ageUsuarios;
    @JoinColumns({
        @JoinColumn(name = "AGE_PERFIL_CODIGO", referencedColumnName = "CODIGO"),
        @JoinColumn(name = "AGE_PERFIL_AGE_LICENC_CODIGO", referencedColumnName = "AGE_LICENC_CODIGO")})
    @ManyToOne(optional = false)
    private AgePerfiles agePerfiles;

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

	public AgeUsuariosPerfiles() {
	}

	public AgeUsuariosPerfilesPK getId() {
		return this.id;
	}

	public void setId(AgeUsuariosPerfilesPK id) {
		this.id = id;
	}

	public Integer getAgePerfilAgeLicencCodigo() {
		return this.agePerfilAgeLicencCodigo;
	}

	public void setAgePerfilAgeLicencCodigo(Integer agePerfilAgeLicencCodigo) {
		this.agePerfilAgeLicencCodigo = agePerfilAgeLicencCodigo;
	}

	public Long getAgePerfilCodigo() {
		return this.agePerfilCodigo;
	}

	public void setAgePerfilCodigo(Long agePerfilCodigo) {
		this.agePerfilCodigo = agePerfilCodigo;
	}

	public String getEstado() {
		return this.estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public Date getFechaDesde() {
		return this.fechaDesde;
	}

	public void setFechaDesde(Date fechaDesde) {
		this.fechaDesde = fechaDesde;
	}

	public Date getFechaEstado() {
		return this.fechaEstado;
	}

	public void setFechaEstado(Date fechaEstado) {
		this.fechaEstado = fechaEstado;
	}

	public Date getFechaHasta() {
		return this.fechaHasta;
	}

	public void setFechaHasta(Date fechaHasta) {
		this.fechaHasta = fechaHasta;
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

	public String getObservacionEstado() {
		return this.observacionEstado;
	}

	public void setObservacionEstado(String observacionEstado) {
		this.observacionEstado = observacionEstado;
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

	public AgeUsuarios getAgeUsuarios() {
		return ageUsuarios;
	}

	public void setAgeUsuarios(AgeUsuarios ageUsuarios) {
		this.ageUsuarios = ageUsuarios;
	}


	public AgePerfiles getAgePerfiles() {
		return agePerfiles;
	}

	public void setAgePerfiles(AgePerfiles agePerfiles) {
		this.agePerfiles = agePerfiles;
	}

}