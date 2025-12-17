package sasf.net.omapi.controller;

import java.util.List;
import java.util.Optional;

import javax.persistence.NoResultException;
import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import sasf.net.omapi.model.has.HasPacientesExternos;
import sasf.net.omapi.model.has.HasPacientesExternosPK;
import sasf.net.omapi.repository.has.HasPacientesExternosRepository;
import sasf.net.omapi.utils.EntidadCamposGenerales;
import sasf.net.omapi.utils.FuncionesGenerales;
import sasf.net.omapi.utils.Globales;
import sasf.net.omapi.utils.ManejadorExcepciones;

@RestController
@RequestMapping("/hasPacientesExternos")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class HasPacientesExternosController {
	@Autowired
	private FuncionesGenerales fg;
	@Autowired
	private TransactionTemplate transactionTemplate;
	@Autowired
	private HasPacientesExternosRepository repository;
	
	@GetMapping(path = "/{codigoLicenciatario}", produces = { MediaType.APPLICATION_JSON_VALUE })
	public List<?> consultar(@PathVariable Long codigoLicenciatario,
			@RequestParam(name = "codigo", required = false) Long codigo,
			@RequestParam(name = "parametro", required = false) String parametro) {
		if(parametro!=null && parametro.length()<4) {
			throw new NoResultException("La cédula o nombre requiere mínimo 4 caracteres");
		}
		if(codigo!=null && codigo!=0l) {
			return repository.buscarPorParametros(codigoLicenciatario, codigo,(parametro== null )? null:parametro.toUpperCase(),Globales.ESTADO_ANULADO);
		}else if(parametro!=null && !parametro.equals("")){
			return repository.buscarPorParametros(codigoLicenciatario, codigo,(parametro== null )? null:parametro.toUpperCase(),Globales.ESTADO_ANULADO);
		}else {
			throw new NoResultException("Se requiere parametro: cédula o nombre, o código como parámetros");
		}
		
		
	}
	
	
	@PutMapping
	public ResponseEntity<?> actualizar(@RequestBody HasPacientesExternos transaccion, HttpServletRequest request) {
		fg.validar(transaccion, HasPacientesExternos.PacienteExternoUpdate.class);
		fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesUpdate.class);
		transaccion.setUbicacionModificacion(request.getRemoteAddr());


		if (!repository.existsById(
				new HasPacientesExternosPK(transaccion.getId().getCodigo(), transaccion.getId().getAgeLicencCodigo()))) {
			return ManejadorExcepciones.error(HttpStatus.NOT_FOUND, null,
					"Paciente Externo con código " + transaccion.getId().getCodigo()+" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()  + " no encontrado");
		}
		validacionesPut(transaccion);
		repository.save(transaccion);

		return new ResponseEntity<>("", HttpStatus.OK);
	}

	void validacionesPut(HasPacientesExternos transaccion) {

		Optional<HasPacientesExternos> pacienteExterno=repository.findById(transaccion.getId());

		if(transaccion.getNombre()==null || transaccion.getNombre().equals("")) {
			transaccion.setNombre(pacienteExterno.get().getNombre());
		}
		if(transaccion.getEdad()==null || transaccion.getEdad()==0) {
			transaccion.setEdad(pacienteExterno.get().getEdad());
		}
		if(transaccion.getGenero()==null || transaccion.getGenero().equals("")) {
			transaccion.setGenero(pacienteExterno.get().getGenero());
		}
		if(transaccion.getEmbarazo()==null || transaccion.getEmbarazo().equals("")) {
			transaccion.setEmbarazo(pacienteExterno.get().getEmbarazo());
		}
		if(transaccion.getPeso()==null || transaccion.getPeso()==0) {
			transaccion.setPeso(pacienteExterno.get().getPeso());
		}
		if(transaccion.getCedulaCliente()==null || transaccion.getCedulaCliente().equals("")) {
			transaccion.setCedulaCliente(pacienteExterno.get().getCedulaCliente());
		}
	}
}
