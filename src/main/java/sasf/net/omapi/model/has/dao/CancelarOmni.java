package sasf.net.omapi.model.has.dao;

import java.util.List;

public class CancelarOmni {
    String estado;
    List<Object> datos;
    String mensaje;

    public CancelarOmni(String estado, List<Object> datos, String mensaje) {
        this.estado = estado;
        this.datos = datos;
        this.mensaje = mensaje;
    }
    public CancelarOmni() {
    }
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }
    public List<Object> getDatos() {
        return datos;
    }
    public void setDatos(List<Object> datos) {
        this.datos = datos;
    }
    public String getMensaje() {
        return mensaje;
    }
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    
}
