package sasf.net.omapi.model.age;

import java.io.Serializable;
import javax.persistence.*;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import java.util.Date;


/**
 * The persistent class for the age_secuencias_primarias database table.
 * 
 */
@Cacheable(false)
@Entity
@Table(name="age_secuencias_primarias")
@NamedQuery(name="AgeSecuenciasPrimaria.findAll", query="SELECT a FROM AgeSecuenciasPrimaria a")
public class AgeSecuenciasPrimaria extends AgeCamposGenerales implements Serializable {
	private static final long serialVersionUID = 1L;

	public interface SecuenciaPrimariaCreation {
	}

	public interface SecuenciaPrimariaUpdate {
	}
	
	@Valid
	@NotNull(groups = {SecuenciaPrimariaCreation.class, SecuenciaPrimariaUpdate.class}, message = "El código de la secuencia primaria no puede ser nulo")
	@Id
	private Integer codigo;

	@NotNull(groups = SecuenciaPrimariaCreation.class, message = "El campo ciclica no puede ser nulo")
	@Pattern(groups = {SecuenciaPrimariaCreation.class, SecuenciaPrimariaUpdate.class}, regexp = "[SN]", message = "El campo ciclica debe ser S o N")
	private String ciclica;

	@NotNull(groups = SecuenciaPrimariaCreation.class, message = "La descripción no puede ser nula")
	@NotBlank(groups = {SecuenciaPrimariaCreation.class, SecuenciaPrimariaUpdate.class}, message = "La descripción no puede ser nula")
	private String descripcion;

	@NotNull(groups = SecuenciaPrimariaCreation.class, message = "El incremento de la secuencia no puede ser nulo")
	@Min(groups = SecuenciaPrimariaCreation.class, value = 1, message = "El incremento de la secuencia debe ser mayor a 0")
	@Column(name="incrementa_en")
	private Integer incrementaEn;

	@Column(name="valor_actual")
	private Integer valorActual;

	@NotNull(groups = SecuenciaPrimariaCreation.class, message = "El inicio de la secuencia no puede ser nulo")
	@Column(name="valor_inicial")
	private Integer valorInicial;
	
	//@Version
    //private Integer version;

	@PrePersist
	void preInsert() {
		this.fechaIngreso = new Date();
		this.fechaEstado = new Date();
		if(this.valorActual == null) {
			this.valorActual = 0;
		}
	}
	
	@PreUpdate
	void preUpdate() {
		this.fechaModificacion = new Date();
		if(this.estado != null){
			this.fechaEstado = new Date();
		}
	}
	
	public AgeSecuenciasPrimaria() {
	}

	public Integer getCodigo() {
		return this.codigo;
	}

	public void setCodigo(Integer codigo) {
		this.codigo = codigo;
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

	public Integer getValorActual() {
		return this.valorActual;
	}

	public void setValorActual(Integer valorActual) {
		this.valorActual = valorActual;
	}

	public Integer getValorInicial() {
		return this.valorInicial;
	}

	public void setValorInicial(Integer valorInicial) {
		this.valorInicial = valorInicial;
	}

	/*public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}*/

}