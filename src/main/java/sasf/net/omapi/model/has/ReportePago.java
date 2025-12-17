package sasf.net.omapi.model.has;

import java.io.Serializable;

public class ReportePago implements Serializable{
    private static final long serialVersionUID = 1L;

    String nombrePaciente;

    String cedulaPaciente;

    String direccion;

    String celularPaciente;

    String monto;

    String descripcionEquipo;

    public String getNombrePaciente() {
        return nombrePaciente;
    }

    public void setNombrePaciente(String nombrePaciente) {
        this.nombrePaciente = nombrePaciente;
    }

    public String getCedulaPaciente() {
        return cedulaPaciente;
    }

    public void setCedulaPaciente(String cedulaPaciente) {
        this.cedulaPaciente = cedulaPaciente;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getCelularPaciente() {
        return celularPaciente;
    }

    public void setCelularPaciente(String celularPaciente) {
        this.celularPaciente = celularPaciente;
    }

    public String getMonto() {
        return monto;
    }

    public void setMonto(String monto) {
        this.monto = monto;
    }

    public String getDescripcionEquipo() {
        return descripcionEquipo;
    }

    public void setDescripcionEquipo(String descripcionEquipo) {
        this.descripcionEquipo = descripcionEquipo;
    }

    public ReportePago(String nombrePaciente, String cedulaPaciente, String direccion, String celularPaciente,
                       String monto, String descripcionEquipo) {
        super();
        this.nombrePaciente = nombrePaciente;
        this.cedulaPaciente = cedulaPaciente;
        this.direccion = direccion;
        this.celularPaciente = celularPaciente;
        this.monto = monto;
        this.descripcionEquipo = descripcionEquipo;
    }

    public ReportePago() {
        super();
        // TODO Auto-generated constructor stub
    }
}
