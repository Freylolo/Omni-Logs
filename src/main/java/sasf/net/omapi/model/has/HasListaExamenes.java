package sasf.net.omapi.model.has;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonProperty;

@Cacheable(false)
@Entity
@Table(name="has_lista_examenes",schema="public")
@NamedQuery(name="HasListaExamenes.findAll", query="SELECT h FROM HasListaExamenes h")
public class HasListaExamenes implements Serializable{

	private static final long serialVersionUID = 1L;

	public interface ListaExamenCreation {}

	public interface ListaExamenUpdate {}

	@Id
	@NotNull(groups = {ListaExamenCreation.class, ListaExamenUpdate.class}, message = "El id de examen no puede ser nulo")
	@Column(name="ID",updatable=false,nullable=false)
	@JsonProperty("ID")
	private Long id;

	@NotNull(groups = {ListaExamenCreation.class}, message = "Tipo no puede ser nulo")
	@Column(name = "TIPO", updatable = true,nullable = false)
	@JsonProperty("TIPO")
	private Integer tipo;

	@NotNull(groups = {ListaExamenCreation.class}, message = "Código del item no puede ser nulo")
	@Column(name = "ITEM_ID", updatable = true,nullable = false)
	@JsonProperty("ITEM_ID")
	private Integer itemId;

	@NotNull(groups = {ListaExamenCreation.class}, message = "Código del padre no puede ser nulo")
	@Column(name = "PADRE_ID", updatable = true,nullable = false)
	@JsonProperty("PADRE_ID")
	private Integer padreId;

	@NotNull(groups = {ListaExamenCreation.class}, message = "Nivel no puede ser nulo")
	@Column(name = "NIVEL", updatable = true,nullable = false)
	@JsonProperty("NIVEL")
	private Integer nivel;

	@NotNull(groups = {ListaExamenCreation.class}, message = "Orden no puede ser nulo")
	@Column(name = "ORDEN", updatable = true,nullable = false)
	@JsonProperty("ORDEN")
	private Integer orden;

	@NotNull(groups = {ListaExamenCreation.class}, message = "Lado no puede ser nulo")
	@Column(name = "LADO", updatable = true,nullable = false)
	@JsonProperty("LADO")
	private Integer lado;

	@NotNull(groups = {ListaExamenCreation.class}, message = "Elección no puede ser nulo")
	@Column(name = "ELECCION", updatable = true,nullable = false)
	@JsonProperty("ELECCION")
	private Integer eleccion;

	@NotNull(groups = {ListaExamenCreation.class}, message = "Texto no puede ser nulo")
	@NotBlank(groups = {ListaExamenCreation.class}, message = "Texto no puede estar vacío")
	@Size(max = 500,message = "Texto debe tener máximo 500 caracteres")
	@Column(name = "TEXTO", updatable = true,nullable = false,length = 500)
	@JsonProperty("TEXTO")
	private String texto;

	@NotNull(groups = ListaExamenCreation.class, message = "El estado no puede ser nulo")
	@Pattern(groups = { ListaExamenCreation.class,
			ListaExamenUpdate.class }, regexp = "[AIN]", message = "El estado debe ser A o I")
	@Column(name="ESTADO")
	@JsonProperty("ESTADO")
	private String estado;

	@NotNull(groups = ListaExamenCreation.class, message = "El usuario no puede ser nulo")
	@Column(name = "USUARIO_ID", updatable = false)
	@JsonProperty("USUARIO_ID")
	private String usuarioId;

	@Column(name = "FECHA_ING", updatable = false)
	@JsonProperty("FECHA_ING")
	private Date fechaIng;

	@Column(name = "FECHA_MOD", insertable = false)
	@JsonProperty("FECHA_MOD")
	private Date fechaMod;

	@NotNull(groups = ListaExamenUpdate.class, message = "El usuario de modiicación no puede ser nulo")
	@Column(name = "USUARIO_MOD", updatable = false)
	@JsonProperty("USUARIO_MOD")
	private String usuarioMod;

	@PrePersist
	void preInsert() {
		this.fechaIng = new Date();
	}

	@PreUpdate
	void preUpdate() {
		this.fechaMod = new Date();
	}

	public HasListaExamenes() {
		super();
	}

	public HasListaExamenes(
			@NotNull(groups = { ListaExamenCreation.class,
					ListaExamenUpdate.class }, message = "El id de examen no puede ser nulo") Long id,
			@NotNull(groups = ListaExamenCreation.class, message = "Tipo no puede ser nulo") Integer tipo,
			@NotNull(groups = ListaExamenCreation.class, message = "Código del item no puede ser nulo") Integer itemId,
			@NotNull(groups = ListaExamenCreation.class, message = "Código del padre no puede ser nulo") Integer padreId,
			@NotNull(groups = ListaExamenCreation.class, message = "Nivel no puede ser nulo") Integer nivel,
			@NotNull(groups = ListaExamenCreation.class, message = "Orden no puede ser nulo") Integer orden,
			@NotNull(groups = ListaExamenCreation.class, message = "Lado no puede ser nulo") Integer lado,
			@NotNull(groups = ListaExamenCreation.class, message = "Elección no puede ser nulo") Integer eleccion,
			@NotNull(groups = ListaExamenCreation.class, message = "Texto no puede ser nulo") @NotBlank(groups = ListaExamenCreation.class, message = "Texto no puede estar vacío") @Size(max = 500, message = "Texto debe tener máximo 500 caracteres") String texto,
			@NotNull(groups = ListaExamenCreation.class, message = "El estado no puede ser nulo") @Pattern(groups = {
					ListaExamenCreation.class,
					ListaExamenUpdate.class }, regexp = "[AIN]", message = "El estado debe ser A o I") String estado,
			@NotNull(groups = ListaExamenCreation.class, message = "El usuario no puede ser nulo") String usuarioId,
			Date fechaIng, Date fechaMod,
			@NotNull(groups = ListaExamenUpdate.class, message = "El usuario de modificación no puede ser nulo") String usuarioMod) {
		super();
		this.id = id;
		this.tipo = tipo;
		this.itemId = itemId;
		this.padreId = padreId;
		this.nivel = nivel;
		this.orden = orden;
		this.lado = lado;
		this.eleccion = eleccion;
		this.texto = texto;
		this.estado = estado;
		this.usuarioId = usuarioId;
		this.fechaIng = fechaIng;
		this.fechaMod = fechaMod;
		this.usuarioMod = usuarioMod;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Integer getTipo() {
		return tipo;
	}

	public void setTipo(Integer tipo) {
		this.tipo = tipo;
	}

	public Integer getItemId() {
		return itemId;
	}

	public void setItemId(Integer itemId) {
		this.itemId = itemId;
	}

	public Integer getPadreId() {
		return padreId;
	}

	public void setPadreId(Integer padreId) {
		this.padreId = padreId;
	}

	public Integer getNivel() {
		return nivel;
	}

	public void setNivel(Integer nivel) {
		this.nivel = nivel;
	}

	public Integer getOrden() {
		return orden;
	}

	public void setOrden(Integer orden) {
		this.orden = orden;
	}

	public Integer getLado() {
		return lado;
	}

	public void setLado(Integer lado) {
		this.lado = lado;
	}

	public Integer getEleccion() {
		return eleccion;
	}

	public void setEleccion(Integer eleccion) {
		this.eleccion = eleccion;
	}

	public String getTexto() {
		return texto;
	}

	public void setTexto(String texto) {
		this.texto = texto;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public String getUsuarioId() {
		return usuarioId;
	}

	public void setUsuarioId(String usuarioId) {
		this.usuarioId = usuarioId;
	}

	public Date getFechaIng() {
		return fechaIng;
	}

	public void setFechaIng(Date fechaIng) {
		this.fechaIng = fechaIng;
	}

	public Date getFechaMod() {
		return fechaMod;
	}

	public void setFechaMod(Date fechaMod) {
		this.fechaMod = fechaMod;
	}

	public String getUsuarioMod() {
		return usuarioMod;
	}

	public void setUsuarioMod(String usuarioMod) {
		this.usuarioMod = usuarioMod;
	}

}
