package sasf.net.omapi.model.has;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.validation.constraints.NotNull;

import sasf.net.omapi.model.has.HasLicenciatariosAplicaSecu.LicencAplicaSecuCreation;
import sasf.net.omapi.model.has.HasLicenciatariosAplicaSecu.LicencAplicaSecuUpdate;



@Embeddable
public class HasLicenciatariosAplicaSecuPK implements Serializable {
	private static final long serialVersionUID = 1L;

	@NotNull(groups = {LicencAplicaSecuCreation.class,LicencAplicaSecuUpdate.class}, message = "El código de la secuencia no puede ser nulo")
	private Integer codigo;

	@NotNull(groups = {LicencAplicaSecuCreation.class, LicencAplicaSecuUpdate.class}, message = "El código del licenciatario no puede ser nulo")
	@Column(name="has_lic_ap_age_licenc_codigo")
	private Integer hasLicApAgeLicencCodigo;

	@NotNull(groups = {LicencAplicaSecuCreation.class, LicencAplicaSecuUpdate.class}, message = "El código de la aplicación no puede ser nulo")
	@Column(name="has_lic_ap_age_aplica_codigo")
	private Integer hasLicApAgeAplicaCodigo;

	public HasLicenciatariosAplicaSecuPK() {
		super();
	}

	public HasLicenciatariosAplicaSecuPK(@NotNull(groups = { LicencAplicaSecuCreation.class,
			LicencAplicaSecuUpdate.class }, message = "El código de la secuencia no puede ser nulo") Integer codigo,
			@NotNull(groups = { LicencAplicaSecuCreation.class,
					LicencAplicaSecuUpdate.class }, message = "El código del licenciatario no puede ser nulo") Integer hasLicApAgeLicencCodigo,
			@NotNull(groups = { LicencAplicaSecuCreation.class,
					LicencAplicaSecuUpdate.class }, message = "El código de la aplicación no puede ser nulo") Integer hasLicApAgeAplicaCodigo) {
		super();
		this.codigo = codigo;
		this.hasLicApAgeLicencCodigo = hasLicApAgeLicencCodigo;
		this.hasLicApAgeAplicaCodigo = hasLicApAgeAplicaCodigo;
	}

	public Integer getCodigo() {
		return codigo;
	}

	public void setCodigo(Integer codigo) {
		this.codigo = codigo;
	}

	public Integer getHasLicApAgeLicencCodigo() {
		return hasLicApAgeLicencCodigo;
	}

	public void setHasLicApAgeLicencCodigo(Integer hasLicApAgeLicencCodigo) {
		this.hasLicApAgeLicencCodigo = hasLicApAgeLicencCodigo;
	}

	public Integer getHasLicApAgeAplicaCodigo() {
		return hasLicApAgeAplicaCodigo;
	}

	public void setHasLicApAgeAplicaCodigo(Integer hasLicApAgeAplicaCodigo) {
		this.hasLicApAgeAplicaCodigo = hasLicApAgeAplicaCodigo;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((codigo == null) ? 0 : codigo.hashCode());
		result = prime * result + ((hasLicApAgeAplicaCodigo == null) ? 0 : hasLicApAgeAplicaCodigo.hashCode());
		result = prime * result + ((hasLicApAgeLicencCodigo == null) ? 0 : hasLicApAgeLicencCodigo.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if ((obj == null) || (getClass() != obj.getClass()))
			return false;
		HasLicenciatariosAplicaSecuPK other = (HasLicenciatariosAplicaSecuPK) obj;
		if (codigo == null) {
			if (other.codigo != null)
				return false;
		} else if (!codigo.equals(other.codigo))
			return false;
		if (hasLicApAgeAplicaCodigo == null) {
			if (other.hasLicApAgeAplicaCodigo != null)
				return false;
		} else if (!hasLicApAgeAplicaCodigo.equals(other.hasLicApAgeAplicaCodigo))
			return false;
		if (hasLicApAgeLicencCodigo == null) {
			if (other.hasLicApAgeLicencCodigo != null)
				return false;
		} else if (!hasLicApAgeLicencCodigo.equals(other.hasLicApAgeLicencCodigo))
			return false;
		return true;
	}



}
