package sasf.net.omapi.model.has.transfer;


import java.text.SimpleDateFormat;
import java.util.Date;


import sasf.net.omapi.model.has.HasDetalleCita;

public class IngresoCita extends HasDetalleCita {

	private String latActual;

	private String lngActual;

    private Date fecha;

    private Date hora;

    private Integer duracion;

    private Long hagPacienCodigo;

    private Integer hagPacienLicencCodigo;

    private String valor;

    private Boolean pagoEnLinea;

    private String email;

    private String primerNombre;

    private String segundoNombre;
    private String primerApellido;
    private String segundoApellido;
    private String cedula;
    
    private String codigoSucursalOmni;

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

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getEstadoAgenda() {
        return estadoAgenda;
    }

    public void setEstadoAgenda(String estadoAgenda) {
        this.estadoAgenda = estadoAgenda;
    }

    private String estadoAgenda;

    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }

    public Boolean getPagoEnLinea() {
        return pagoEnLinea;
    }

    public void setPagoEnLinea(Boolean pagoEnLinea) {
        this.pagoEnLinea = pagoEnLinea;
    }

    public Integer getHagPacienLicencCodigo() {
        return hagPacienLicencCodigo;
    }

    public void setHagPacienLicencCodigo(Integer hagPacienLicencCodigo) {
        this.hagPacienLicencCodigo = hagPacienLicencCodigo;
    }

    public Date getFecha() {
        return fecha;
    }
    public String getFechaF(){
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
        return formatter.format(fecha);
    }

    public Long getHagPacienCodigo() {
        return hagPacienCodigo;
    }

    public void setHagPacienCodigo(Long hagPacienCodigo) {
        this.hagPacienCodigo = hagPacienCodigo;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public Date getHora() {
        return hora;
    }
    public String getHoraF(){
        SimpleDateFormat formatter = new SimpleDateFormat("HH:mm");
        return formatter.format(hora);
    }

    public void setHora(Date hora) {
        this.hora = hora;
    }

    public Integer getDuracion() {
        return duracion;
    }

    public void setDuracion(Integer duracion) {
        this.duracion = duracion;
    }



    public String getLatActual() {
        return latActual;
    }

    public void setLatActual(String latActual) {
        this.latActual = latActual;
    }

    public String getLngActual() {
        return lngActual;
    }

    public void setLngActual(String lngActual) {
        this.lngActual = lngActual;
    }

    public IngresoCita() {
        super();
    }

    @Override
    public String toString() {
        return "IngresoCita [latActual=" + latActual + ", lngActual=" + lngActual + ", estado=" + estado
                + ", fechaIngreso=" + fechaIngreso + ", fechaModificacion=" + fechaModificacion + ", usuarioIngreso="
                + usuarioIngreso + ", usuarioModificacion=" + usuarioModificacion + "]";
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCodigoSucursalOmni() {
        return codigoSucursalOmni;
    }

    public void setCodigoSucursalOmni(String codigoSucursalOmni) {
        this.codigoSucursalOmni = codigoSucursalOmni;
    }
    


}
