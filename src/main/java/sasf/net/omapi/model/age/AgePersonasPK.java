package sasf.net.omapi.model.age;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

import sasf.net.omapi.model.age.AgePersonas.PersonaCreation;
import sasf.net.omapi.model.age.AgePersonas.PersonaUpdate;

/**
 * The primary key class for the age_personas database table.
 * 
 */
@Embeddable
public class AgePersonasPK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@NotNull(groups = PersonaUpdate.class, message = "El código de la persona no puede ser nulo")
	private Long codigo;

	@NotNull(groups = {PersonaCreation.class, PersonaUpdate.class}, message = "El código del licenciatario no puede ser nulo")
	@Column(name="age_licenc_codigo")
	private Integer ageLicencCodigo;

	public AgePersonasPK(
			@NotNull(groups = PersonaUpdate.class, message = "El código de la persona no puede ser nulo") Long codigo,
			@NotNull(groups = { PersonaCreation.class,
					PersonaUpdate.class }, message = "El código del licenciatario no puede ser nulo") Integer ageLicencCodigo) {
		super();
		this.codigo = codigo;
		this.ageLicencCodigo = ageLicencCodigo;
	}
	public AgePersonasPK() {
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
		if (!(other instanceof AgePersonasPK)) {
			return false;
		}
		AgePersonasPK castOther = (AgePersonasPK)other;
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