package sasf.net.omapi.model.has.dao;

public class CancelarCita {
    
	private Long hasDetalleCitaCodigo;

	private Integer ageLicencCodigo;

	private String correo;
	
	private String primerApellido;

	private String segundoApellido;

	private String primerNombre;

	private String segundoNombre;
	
	private String cedula;

	public String getPrimerApellido() {
		return primerApellido;
	}

	public void setPrimerApellido(String primerApellido) {
		this.primerApellido = primerApellido;
	}

	public String getSegundoApellido() {
		return segundoApellido;
	}

	public void setSegundoApellido(String segundoApellido) {
		this.segundoApellido = segundoApellido;
	}

	public String getPrimerNombre() {
		return primerNombre;
	}

	public void setPrimerNombre(String primerNombre) {
		this.primerNombre = primerNombre;
	}

	public String getSegundoNombre() {
		return segundoNombre;
	}

	public void setSegundoNombre(String segundoNombre) {
		this.segundoNombre = segundoNombre;
	}

	public String getCedula() {
		return cedula;
	}

	public void setCedula(String cedula) {
		this.cedula = cedula;
	}

	public Integer getAgeLicencCodigo() {
		return ageLicencCodigo;
	}

	public void setAgeLicencCodigo(Integer ageLicencCodigo) {
		this.ageLicencCodigo = ageLicencCodigo;
	}

	CancelarCita(){}

	public Long getHasDetalleCitaCodigo() {
		return hasDetalleCitaCodigo;
	}

	public void setHasDetalleCitaCodigo(Long hasDetalleCitaCodigo) {
		this.hasDetalleCitaCodigo = hasDetalleCitaCodigo;
	}

	public String getCorreo() {
		return correo;
	}

	public void setCorreo(String correo) {
		this.correo = correo;
	}

}
