package sasf.net.omapi.model.age;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

import sasf.net.omapi.model.age.AgeLicenciatariosAplicaSecu.LicencAplicaSecuCreation;
import sasf.net.omapi.model.age.AgeLicenciatariosAplicaSecu.LicencAplicaSecuUpdate;

/**
 * The primary key class for the age_licenciatarios_aplica_secu database table.
 * 
 */
@Embeddable
public class AgeLicenciatariosAplicaSecuPK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@NotNull(groups = {LicencAplicaSecuCreation.class, LicencAplicaSecuUpdate.class}, message = "El código de la secuencia no puede ser nulo")
	private Integer codigo;

	@NotNull(groups = {LicencAplicaSecuCreation.class, LicencAplicaSecuUpdate.class}, message = "El código del licenciatario no puede ser nulo")
	@Column(name="age_lic_ap_age_licenc_codigo")
	private Integer ageLicApAgeLicencCodigo;

	@NotNull(groups = {LicencAplicaSecuCreation.class, LicencAplicaSecuUpdate.class}, message = "El código de la aplicación no puede ser nulo")
	@Column(name="age_lic_ap_age_aplica_codigo")
	private Integer ageLicApAgeAplicaCodigo;

	public AgeLicenciatariosAplicaSecuPK(Integer codigo, Integer ageLicApAgeLicencCodigo,
			Integer ageLicApAgeAplicaCodigo) {
		super();
		this.codigo = codigo;
		this.ageLicApAgeLicencCodigo = ageLicApAgeLicencCodigo;
		this.ageLicApAgeAplicaCodigo = ageLicApAgeAplicaCodigo;
	}
	public AgeLicenciatariosAplicaSecuPK() {
	}
	public Integer getCodigo() {
		return this.codigo;
	}
	public void setCodigo(Integer codigo) {
		this.codigo = codigo;
	}
	public Integer getAgeLicApAgeLicencCodigo() {
		return this.ageLicApAgeLicencCodigo;
	}
	public void setAgeLicApAgeLicencCodigo(Integer ageLicApAgeLicencCodigo) {
		this.ageLicApAgeLicencCodigo = ageLicApAgeLicencCodigo;
	}
	public Integer getAgeLicApAgeAplicaCodigo() {
		return this.ageLicApAgeAplicaCodigo;
	}
	public void setAgeLicApAgeAplicaCodigo(Integer ageLicApAgeAplicaCodigo) {
		this.ageLicApAgeAplicaCodigo = ageLicApAgeAplicaCodigo;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof AgeLicenciatariosAplicaSecuPK)) {
			return false;
		}
		AgeLicenciatariosAplicaSecuPK castOther = (AgeLicenciatariosAplicaSecuPK)other;
		return 
			this.codigo.equals(castOther.codigo)
			&& this.ageLicApAgeLicencCodigo.equals(castOther.ageLicApAgeLicencCodigo)
			&& this.ageLicApAgeAplicaCodigo.equals(castOther.ageLicApAgeAplicaCodigo);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.codigo.hashCode();
		hash = hash * prime + this.ageLicApAgeLicencCodigo.hashCode();
		hash = hash * prime + this.ageLicApAgeAplicaCodigo.hashCode();
		
		return hash;
	}
}