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

import sasf.net.omapi.utils.EntidadCamposGenerales;

@Cacheable(false)
@Entity
@Table(name = "has_pagos_logs")
@NamedQuery(name = "HasPagosLogs.findAll", query = "SELECT a FROM HasPagosLogs a")
public class HasPagosLogs extends EntidadCamposGenerales implements Serializable {
	private static final long serialVersionUID = 1L;

	public interface PagoLogCreation {
	}

	public interface PagoLogUpdate {
	}

	@Id
	private Integer codigo;

	@Column(name = "has_agenda_codigo")
	private Long hasAgendaCodigo;

	@Column(name = "has_pago_codigo")
	private Long hasPagoCodigo;

	@Column(name = "referencia")
	private String referencia;

	@Column(name = "fecha")
	private Date fecha;

	@Column(name = "mensaje")
	private String mensaje;

	@PrePersist
	void preInsert() {
		this.fechaIngreso = new Date();
		this.fechaEstado = new Date();
	}

	@PreUpdate
	void preUpdate() {
		this.fechaModificacion = new Date();
		if (this.estado != null) {
			this.fechaEstado = new Date();
		}
	}

	public Integer getCodigo() {
		return codigo;
	}

	public void setCodigo(Integer codigo) {
		this.codigo = codigo;
	}

	public Long getHasAgendaCodigo() {
		return hasAgendaCodigo;
	}

	public void setHasAgendaCodigo(Long hasAgendaCodigo) {
		this.hasAgendaCodigo = hasAgendaCodigo;
	}

	public Long getHasPagoCodigo() {
		return hasPagoCodigo;
	}

	public void setHasPagoCodigo(Long hasPagoCodigo) {
		this.hasPagoCodigo = hasPagoCodigo;
	}

	public String getReferencia() {
		return referencia;
	}

	public void setReferencia(String referencia) {
		this.referencia = referencia;
	}

	public Date getFecha() {
		return fecha;
	}

	public void setFecha(Date fecha) {
		this.fecha = fecha;
	}

	public String getMensaje() {
		return mensaje;
	}

	public void setMensaje(String mensaje) {
		this.mensaje = mensaje;
	}

	public HasPagosLogs() {
		super();
	}

	public HasPagosLogs(Integer codigo, Long hasAgendaCodigo, Long hasPagoCodigo, String referencia, Date fecha,
			String mensaje) {
		super();
		this.codigo = codigo;
		this.hasAgendaCodigo = hasAgendaCodigo;
		this.hasPagoCodigo = hasPagoCodigo;
		this.referencia = referencia;
		this.fecha = fecha;
		this.mensaje = mensaje;
	}

}
