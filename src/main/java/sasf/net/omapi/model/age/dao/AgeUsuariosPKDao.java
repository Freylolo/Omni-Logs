package sasf.net.omapi.model.age.dao;

import java.io.Serializable;

public class AgeUsuariosPKDao implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	private Long codigo;

	private Integer ageLicencCodigo;

	public AgeUsuariosPKDao(Long codigo, Integer ageLicencCodigo) {
		super();
		this.codigo = codigo;
		this.ageLicencCodigo = ageLicencCodigo;
	}
	public AgeUsuariosPKDao() {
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
}