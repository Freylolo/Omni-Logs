package sasf.net.omapi.model.age;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

import sasf.net.omapi.model.age.AgeUsuariosPerfiles.UsuarioPerfilCreation;
import sasf.net.omapi.model.age.AgeUsuariosPerfiles.UsuarioPerfilUpdate;

/**
 * The primary key class for the age_usuarios_perfiles database table.
 * 
 */
@Embeddable
public class AgeUsuariosPerfilesPK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@NotNull(groups = UsuarioPerfilUpdate.class, message = "El código del usuario perfil no puede ser nulo")
	private Integer codigo;

	@NotNull(groups = {UsuarioPerfilCreation.class, UsuarioPerfilUpdate.class}, message = "El código del usuario no puede ser nulo")
	@Column(name="age_usuari_codigo", insertable = false, updatable = false)
	private Long ageUsuariCodigo;

	@NotNull(groups = {UsuarioPerfilCreation.class, UsuarioPerfilUpdate.class}, message = "El código del licenciatario no puede ser nulo")
	@Column(name="age_usuari_age_licenc_codigo", insertable = false, updatable = false)
	private Integer ageUsuariAgeLicencCodigo;

	public AgeUsuariosPerfilesPK(
			@NotNull(groups = UsuarioPerfilUpdate.class, message = "El código del usuario perfil no puede ser nulo") Integer codigo,
			@NotNull(groups = { UsuarioPerfilCreation.class,
					UsuarioPerfilUpdate.class }, message = "El código del usuario no puede ser nulo") Long ageUsuariCodigo,
			@NotNull(groups = { UsuarioPerfilCreation.class,
					UsuarioPerfilUpdate.class }, message = "El código del licenciatario no puede ser nulo") Integer ageUsuariAgeLicencCodigo) {
		super();
		this.codigo = codigo;
		this.ageUsuariCodigo = ageUsuariCodigo;
		this.ageUsuariAgeLicencCodigo = ageUsuariAgeLicencCodigo;
	}
	public AgeUsuariosPerfilesPK() {
	}
	public Integer getCodigo() {
		return this.codigo;
	}
	public void setCodigo(Integer codigo) {
		this.codigo = codigo;
	}
	public Long getAgeUsuariCodigo() {
		return this.ageUsuariCodigo;
	}
	public void setAgeUsuariCodigo(Long ageUsuariCodigo) {
		this.ageUsuariCodigo = ageUsuariCodigo;
	}
	public Integer getAgeUsuariAgeLicencCodigo() {
		return this.ageUsuariAgeLicencCodigo;
	}
	public void setAgeUsuariAgeLicencCodigo(Integer ageUsuariAgeLicencCodigo) {
		this.ageUsuariAgeLicencCodigo = ageUsuariAgeLicencCodigo;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof AgeUsuariosPerfilesPK)) {
			return false;
		}
		AgeUsuariosPerfilesPK castOther = (AgeUsuariosPerfilesPK)other;
		return 
			this.codigo.equals(castOther.codigo)
			&& this.ageUsuariCodigo.equals(castOther.ageUsuariCodigo)
			&& this.ageUsuariAgeLicencCodigo.equals(castOther.ageUsuariAgeLicencCodigo);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.codigo.hashCode();
		hash = hash * prime + this.ageUsuariCodigo.hashCode();
		hash = hash * prime + this.ageUsuariAgeLicencCodigo.hashCode();
		
		return hash;
	}
}