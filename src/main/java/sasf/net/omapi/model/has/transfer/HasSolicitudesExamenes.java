package sasf.net.omapi.model.has.transfer;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

import sasf.net.omapi.model.has.HasSolicitudesExamenesCab;
import sasf.net.omapi.model.has.HasSolicitudesExamenesDet;

public class HasSolicitudesExamenes implements Serializable{
	private static final long serialVersionUID = 1L;

	private HasSolicitudesExamenesCab cabecera;

	private List<HasSolicitudesExamenesDet> detalles;

	public HasSolicitudesExamenes(HasSolicitudesExamenesCab cabecera, List<HasSolicitudesExamenesDet> detalles) {
		super();
		this.cabecera = cabecera;
		this.detalles = detalles;
	}

	public HasSolicitudesExamenesCab getCabecera() {
		return cabecera;
	}

	public void setCabecera(HasSolicitudesExamenesCab cabecera) {
		this.cabecera = cabecera;
	}

	public List<HasSolicitudesExamenesDet> getDetalles() {
		return detalles;
	}

	public void setDetalles(List<HasSolicitudesExamenesDet> detalles) {
		this.detalles = detalles;
	}

	public void sortDetalles(){
		Collections.sort(this.detalles);
	}


}
