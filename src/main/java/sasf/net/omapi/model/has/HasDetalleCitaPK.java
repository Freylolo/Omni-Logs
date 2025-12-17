package sasf.net.omapi.model.has;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

import sasf.net.omapi.model.age.AgePerfiles.PerfilCreation;
import sasf.net.omapi.model.age.AgePerfiles.PerfilUpdate;

/**
 * The primary key class for the age_perfiles database table.
 * 
 */
@Embeddable
public class HasDetalleCitaPK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@NotNull(groups = PerfilUpdate.class, message = "El código del detalle cita no puede ser nulo")
	@Column(name="codigo",length = 5,nullable = false,updatable = false)
	private Long codigo;

	@NotNull(groups = {PerfilCreation.class, PerfilUpdate.class}, message = "El código del licenciatario no puede ser nulo")
	@Column(name="age_licenc_codigo")
	private Integer ageLicencCodigo;

	public HasDetalleCitaPK(Long codigo, Integer ageLicencCodigo) {
		super();
		this.codigo = codigo;
		this.ageLicencCodigo = ageLicencCodigo;
	}
	public HasDetalleCitaPK() {
	}
	public Long getCodigo() {
		return codigo;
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
		if (!(other instanceof HasDetalleCitaPK)) {
			return false;
		}
		HasDetalleCitaPK castOther = (HasDetalleCitaPK)other;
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