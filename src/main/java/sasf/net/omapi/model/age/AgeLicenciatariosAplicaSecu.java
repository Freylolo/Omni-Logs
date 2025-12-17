package sasf.net.omapi.model.age;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import java.util.Date;

/**
 * The persistent class for the age_licenciatarios_aplica_secu database table.
 * 
 */
@Cacheable(false)
@Entity
@Table(name="age_licenciatarios_aplica_secu")
@NamedQuery(name="AgeLicenciatariosAplicaSecu.findAll", query="SELECT a FROM AgeLicenciatariosAplicaSecu a")
public class AgeLicenciatariosAplicaSecu extends AgeCamposGenerales implements Serializable {
	private static final long serialVersionUID = 1L;

	public interface LicencAplicaSecuCreation {
	}

	public interface LicencAplicaSecuUpdate {
	}
	
	@Valid
	@NotNull(groups = LicencAplicaSecuUpdate.class, message = "El código de la secuencia por licenciatario no puede ser nulo")
	@EmbeddedId
	private AgeLicenciatariosAplicaSecuPK id;

	@NotNull(groups = LicencAplicaSecuCreation.class, message = "El campo ciclica no puede ser nulo")
	@Pattern(groups = {LicencAplicaSecuCreation.class, LicencAplicaSecuUpdate.class}, regexp = "[SN]", message = "El campo ciclica debe ser S o N")
	private String ciclica;

	@NotNull(groups = LicencAplicaSecuCreation.class, message = "La descripción no puede ser nula")
	private String descripcion;

	@NotNull(groups = LicencAplicaSecuCreation.class, message = "El incremento de la secuencia no puede ser nulo")
	@Min(groups = LicencAplicaSecuCreation.class, value = 1, message = "El incremento de la secuencia debe ser mayor a 0")
	@Column(name="incrementa_en")
	private Integer incrementaEn;

	@Column(name="valor_actual")
	private Long valorActual;

	@NotNull(groups = LicencAplicaSecuCreation.class, message = "El inicio de la secuencia no puede ser nulo")
	@Column(name="valor_inicial")
	private Long valorInicial;

	@PrePersist
	void preInsert() {
		this.fechaIngreso = new Date();
		this.fechaEstado = new Date();
		if(this.valorActual == null) {
			this.valorActual = 0l;
		}
	}
	
	@PreUpdate
	void preUpdate() {
		this.fechaModificacion = new Date();
	}
	
	public AgeLicenciatariosAplicaSecu() {
	}

	public AgeLicenciatariosAplicaSecuPK getId() {
		return this.id;
	}

	public void setId(AgeLicenciatariosAplicaSecuPK id) {
		this.id = id;
	}

	public String getCiclica() {
		return this.ciclica;
	}

	public void setCiclica(String ciclica) {
		this.ciclica = ciclica;
	}

	public String getDescripcion() {
		return this.descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Integer getIncrementaEn() {
		return this.incrementaEn;
	}

	public void setIncrementaEn(Integer incrementaEn) {
		this.incrementaEn = incrementaEn;
	}

	public Long getValorActual() {
		return this.valorActual;
	}

	public void setValorActual(Long valorActual) {
		this.valorActual = valorActual;
	}

	public Long getValorInicial() {
		return this.valorInicial;
	}

	public void setValorInicial(Long valorInicial) {
		this.valorInicial = valorInicial;
	}

}