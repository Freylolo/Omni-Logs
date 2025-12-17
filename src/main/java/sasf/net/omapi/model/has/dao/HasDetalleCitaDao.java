package sasf.net.omapi.model.has.dao;



import sasf.net.omapi.model.has.HasAgendas;
import sasf.net.omapi.model.has.HasDetalleCita;

public class HasDetalleCitaDao extends HasDetalleCita{
   
    private String seguro;
    private String especialidad;
    private HasAgendas agenda;


    public HasDetalleCitaDao(HasDetalleCita hasDetallesCita , String seguro, String especialidad,
            HasAgendas agenda) {
        super(hasDetallesCita.getId(), hasDetallesCita.getHasAgendasLicencCodigo(), hasDetallesCita.getHasAgendasCodigo(), hasDetallesCita.getMedico(), hasDetallesCita.getSucursal(), hasDetallesCita.getDireccion(), hasDetallesCita.getTelefono(), hasDetallesCita.getHasEspecialidadId(),
                hasDetallesCita.getHasSegurosId(), hasDetallesCita.getCodigoCita(), hasDetallesCita.getOtroSeguro());
        this.seguro = seguro;
        this.especialidad = especialidad;
        this.agenda = agenda;
        this.estado = hasDetallesCita.getEstado();
        this.fechaIngreso = hasDetallesCita.getFechaIngreso();
        this.fechaModificacion = hasDetallesCita.getFechaModificacion();
        this.usuarioIngreso = hasDetallesCita.getUsuarioIngreso();
        this.usuarioModificacion = hasDetallesCita.getUsuarioModificacion();
    }


    

    public String getSeguro() {
        return seguro;
    }

    public void setSeguro(String seguro) {
        this.seguro = seguro;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String localidad) {
        this.especialidad = localidad;
    }

    public HasAgendas getAgenda() {
        return agenda;
    }

    public void setAgenda(HasAgendas agenda) {
        this.agenda = agenda;
    }
    
}
