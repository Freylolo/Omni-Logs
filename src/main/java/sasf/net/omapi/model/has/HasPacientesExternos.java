package sasf.net.omapi.model.has;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.NamedQuery;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import sasf.net.omapi.utils.EntidadCamposGenerales;
import sasf.net.omapi.utils.Globales;

@Cacheable(false)
@Entity
@Table(name="has_pacientes_externos",schema="public")
@NamedQuery(name="HasPacientesExternos.findAll", query="SELECT h FROM HasPacientesExternos h")
public class HasPacientesExternos extends EntidadCamposGenerales implements Serializable{
	private static final long serialVersionUID = 1L;
	
	public interface PacienteExternoCreation{}
	
	public interface PacienteExternoUpdate{}
	
	@Valid
	@NotNull(groups = {PacienteExternoCreation.class, PacienteExternoUpdate.class}, message = "El id del paciente externo no puede ser nulo")
	@EmbeddedId
	private HasPacientesExternosPK id;
	
	@Column(name = "cedula_cliente", updatable = true, nullable = true, length=13)
	private String cedulaCliente;
	
	@Size(groups = {PacienteExternoCreation.class, PacienteExternoUpdate.class},max = 200, message = "El nombre del paciente debe tener máximo 200 caracteres")
	@Column(name = "nombre", updatable = true, nullable = true, length=200)
	private String nombre;
	
	@Min(groups = {PacienteExternoCreation.class, PacienteExternoUpdate.class},value=0)
	@Column(name = "edad", updatable = true, nullable = true)
	private Integer edad;
	
	@Column(name = "genero", updatable = true, nullable = true, length=1)
	@Pattern( groups = {PacienteExternoCreation.class, PacienteExternoUpdate.class},regexp = "["+Globales.GENERO_FEMENINO+Globales.GENERO_MASCULINO+"]", message = "Sexo debe ser "+Globales.GENERO_FEMENINO+": Femenino o "+ Globales.GENERO_MASCULINO+": Masculino")
	private String genero;

	@Column(name = "embarazo", updatable = true, nullable = true, length=1)	@Pattern(groups = {PacienteExternoCreation.class, PacienteExternoUpdate.class}, regexp = "["+Globales.NO+Globales.SI+"]", message = "Embarazo debe ser "+Globales.SI+": Sí o "+ Globales.NO+": No")
	private String embarazo;
	
	@Min(groups = {PacienteExternoCreation.class, PacienteExternoUpdate.class},value=0)
	@Column(name = "peso", updatable = true, nullable = true)
	private Integer peso;
	
	@Column(name = "talla", updatable = true, nullable = true, length=255)
	private String talla;
	
	@Column(name = "tratamiento_antibiotico", updatable = true, nullable = true, length=255)
	private String tratamientoAntibiotico;
	
	@Column(name = "fecha_nacimiento", updatable = true, nullable = true)
	private Date fechaNacimiento;
	
	@Column(name = "correo_cliente", updatable = true, nullable = true, length=200)
	private String correoCliente;
	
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

	public HasPacientesExternosPK getId() {
		return id;
	}

	public void setId(HasPacientesExternosPK id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public Integer getEdad() {
		return edad;
	}

	public void setEdad(Integer edad) {
		this.edad = edad;
	}

	public String getGenero() {
		return genero;
	}

	public void setGenero(String genero) {
		this.genero = genero;
	}

	public String getEmbarazo() {
		return embarazo;
	}

	public void setEmbarazo(String embarazo) {
		this.embarazo = embarazo;
	}

	public Integer getPeso() {
		return peso;
	}

	public void setPeso(Integer peso) {
		this.peso = peso;
	}

	public String getCedulaCliente() {
		return cedulaCliente;
	}

	public void setCedulaCliente(String cedulaCliente) {
		this.cedulaCliente = cedulaCliente;
	}

	public String getTalla() {
		return talla;
	}

	public void setTalla(String talla) {
		this.talla = talla;
	}

	public String getTratamientoAntibiotico() {
		return tratamientoAntibiotico;
	}

	public Date getFechaNacimiento() {
		return fechaNacimiento;
	}

	public void setFechaNacimiento(Date fechaNacimiento) {
		this.fechaNacimiento = fechaNacimiento;
	}

	public String getCorreoCliente() {
		return correoCliente;
	}

	public void setCorreoCliente(String correoCliente) {
		this.correoCliente = correoCliente;
	}

	public void setTratamientoAntibiotico(String tratamientoAntibiotico) {
		this.tratamientoAntibiotico = tratamientoAntibiotico;
	}

	public HasPacientesExternos() {
		super();
		// TODO Auto-generated constructor stub
	}

	public HasPacientesExternos(@Valid @NotNull(groups = { PacienteExternoCreation.class,
			PacienteExternoUpdate.class }, message = "El id del paciente externo no puede ser nulo") HasPacientesExternosPK id,
			String cedulaCliente,
			@Size(groups = { PacienteExternoCreation.class,
					PacienteExternoUpdate.class }, max = 200, message = "El nombre del paciente debe tener máximo 200 caracteres") String nombre,
			@Min(groups = { PacienteExternoCreation.class, PacienteExternoUpdate.class }, value = 0) Integer edad,
			@Pattern(groups = { PacienteExternoCreation.class,
					PacienteExternoUpdate.class }, regexp = "[FM]", message = "Sexo debe ser F: Femenino o M: Masculino") String genero,
			@Pattern(groups = { PacienteExternoCreation.class,
					PacienteExternoUpdate.class }, regexp = "[NS]", message = "Embarazo debe ser S: Sí o N: No") String embarazo,
			@Min(groups = { PacienteExternoCreation.class, PacienteExternoUpdate.class }, value = 0) Integer peso,
			String talla, String tratamientoAntibiotico, Date fechaNacimiento, String correoCliente) {
		super();
		this.id = id;
		this.cedulaCliente = cedulaCliente;
		this.nombre = nombre;
		this.edad = edad;
		this.genero = genero;
		this.embarazo = embarazo;
		this.peso = peso;
		this.talla = talla;
		this.tratamientoAntibiotico = tratamientoAntibiotico;
		this.fechaNacimiento = fechaNacimiento;
		this.correoCliente = correoCliente;
	}

	
	
}
