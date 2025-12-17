package sasf.net.omapi.model.age;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

import sasf.net.omapi.model.age.AgeUsuarios.UsuarioCreation;
import sasf.net.omapi.model.age.AgeUsuarios.UsuarioUpdate;

/**
 * The primary key class for the age_usuarios database table.
 * 
 */
@Embeddable
public class AgeUsuariosPK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@NotNull(groups = UsuarioUpdate.class, message = "El código del usuario no puede ser nulo")
	private Long codigo;

	@NotNull(groups = {UsuarioCreation.class, UsuarioUpdate.class}, message = "El código del licenciatario no puede ser nulo")
	@Column(name="age_licenc_codigo")
	private Integer ageLicencCodigo;

	public AgeUsuariosPK(Long codigo, Integer ageLicencCodigo) {
		super();
		this.codigo = codigo;
		this.ageLicencCodigo = ageLicencCodigo;
	}
	public AgeUsuariosPK() {
	}
	public Long getCodigo() {
		return this.codigo;
	}
	public void setCodigo(Long codigo) {
		this.codigo = codigo;
	}
	public Integer getAgeLicencCodigo() {
		return this.ageLicencCodigo;
	}
	public void setAgeLicencCodigo(Integer ageLicencCodigo) {
		this.ageLicencCodigo = ageLicencCodigo;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof AgeUsuariosPK)) {
			return false;
		}
		AgeUsuariosPK castOther = (AgeUsuariosPK)other;
		return 
			this.codigo.equals(castOther.codigo)
			&& this.ageLicencCodigo.equals(castOther.ageLicencCodigo);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.codigo.hashCode();
		hash = hash * prime + this.ageLicencCodigo.hashCode();
		
		return hash;
	}
}