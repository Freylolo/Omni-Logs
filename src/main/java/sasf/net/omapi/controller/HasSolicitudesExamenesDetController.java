package sasf.net.omapi.controller;

import java.util.List;
import java.util.Optional;

import javax.persistence.NoResultException;
import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javassist.NotFoundException;
import sasf.net.omapi.model.has.HasListaExamenes;
import sasf.net.omapi.model.has.HasSolicitudesExamenesCab;
import sasf.net.omapi.model.has.HasSolicitudesExamenesCabPK;
import sasf.net.omapi.model.has.HasSolicitudesExamenesDet;
import sasf.net.omapi.model.has.HasSolicitudesExamenesDetPK;
import sasf.net.omapi.repository.has.HasListaExamenesRepository;
import sasf.net.omapi.repository.has.HasSolicitudesExamenesCabRepository;
import sasf.net.omapi.repository.has.HasSolicitudesExamenesDetRepository;
import sasf.net.omapi.utils.EntidadCamposGenerales;
import sasf.net.omapi.utils.FuncionesGenerales;
import sasf.net.omapi.utils.Globales;
import sasf.net.omapi.utils.ManejadorExcepciones;

@RestController
@RequestMapping("/hasSolicitudesExamenesDet")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class HasSolicitudesExamenesDetController {
	@Autowired
	private FuncionesGenerales fg;
	@Autowired
	private TransactionTemplate transactionTemplate;
	@Autowired
	private HasSolicitudesExamenesDetRepository repository;
	@Autowired
	private HasListaExamenesRepository examenRepository;
	@Autowired
	private HasSolicitudesExamenesCabRepository cabRepository;



	@GetMapping(path = "/{codigoLicenciatario}", produces = { MediaType.APPLICATION_JSON_VALUE })
	public List<?> consultar(@PathVariable Long codigoLicenciatario,
			@RequestParam(name = "codigo", required = false) Long codigo,
			@RequestParam(name = "hasIdExamen", required = false) Long hasIdExamen,
			@RequestParam(name = "hasSoCabCodigo", required = false) Long hasSoCabCodigo,
			@RequestParam(name = "notas", required = false) String notas,
			@RequestParam(name = "comentarios", required = false) String comentarios) {

		return repository.buscarPorParametros(codigoLicenciatario, codigo,hasSoCabCodigo,hasIdExamen,
				(notas== null )? null:notas.toUpperCase(),(comentarios== null )? null:comentarios.toUpperCase(),Globales.ESTADO_ANULADO);
	}


	@GetMapping(path = "/{codigoLicenciatario}/{codigo}", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<?> consultarPorId(@PathVariable Long codigoLicenciatario, @PathVariable Long codigo)
			throws NotFoundException {

		HasSolicitudesExamenesDet solicitudExamenDet = repository.findByIdCodigoAndIdHasSoCabAgeLicencCodigo(codigo, codigoLicenciatario);
		if (solicitudExamenDet==null || solicitudExamenDet.getEstado().equals(Globales.ESTADO_ANULADO)) {
			throw new NoResultException("Detalle de solicitud de examen con código " + codigo +" y licenciatario "+codigoLicenciatario+ " no existe");
		}

		return new ResponseEntity<>(solicitudExamenDet, HttpStatus.OK);
	}


//	@PostMapping
//	public ResponseEntity<?> ingresar(@RequestBody HasSolicitudesExamenesDet transaccion,
//			HttpServletRequest request) {
//
//		fg.validar(transaccion, HasSolicitudesExamenesDet.SolicitudExamenDetCreation.class);
//		fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesCreation.class);
//		transaccion.setUbicacionIngreso(request.getRemoteAddr());
//
//		Optional<HasListaExamenes> examen =	examenRepository.findById(transaccion.getHasIdExamen());
//		if(!examen.isPresent() || examen.get().getEstado().equals(Globales.ESTADO_ANULADO)) {
//			throw new DataIntegrityViolationException("Examen con código " +transaccion.getHasIdExamen()+" no existe");
//		}
//		Optional<HasSolicitudesExamenesCab> solicitudExamenCab =	cabRepository.findById(new HasSolicitudesExamenesCabPK(transaccion.getId().getHasSoCabCodigo(), transaccion.getId().getHasSoCabAgeLicencCodigo()));
//		if(!solicitudExamenCab.isPresent() || solicitudExamenCab.get().getEstado().equals(Globales.ESTADO_ANULADO)) {
//			throw new DataIntegrityViolationException("Cabecera de solicitud de examen con código " +transaccion.getId().getHasSoCabCodigo()+" con licenciatario "+ transaccion.getId().getHasSoCabAgeLicencCodigo()+" no existe");
//		}
//
//		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
//
//
//			@Override
//			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
//				Long id = fg.obtenerSecuencia(transaccion.getId().getHasSoCabAgeLicencCodigo().intValue(), Globales.CODIGO_APLICACION,
//						Globales.CODIGO_SECUENCIA_SOLICITUD_EXAMEN_DET);
//				if (id == 0) {
//					throw new DataIntegrityViolationException("Secuencia " + Globales.CODIGO_SECUENCIA_SOLICITUD_EXAMEN_DET
//							+" con licenciatario "+transaccion.getId().getHasSoCabAgeLicencCodigo() + " para la aplicación " + Globales.CODIGO_APLICACION + " no existe");
//				}
//				transaccion.getId().setCodigo(id);
//				if(repository.existsById(transaccion.getId())){
//					throw new DataIntegrityViolationException(
//							"Sub-examen con código " + id +" para el licenciatario "+transaccion.getId().getHasSoCabAgeLicencCodigo()+ " ya existe");
//				}
//				repository.save(transaccion);
//			}
//		});
//
//		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{codigoLicenciatario}/{id}")
//				.buildAndExpand(transaccion.getId().getHasSoCabAgeLicencCodigo(), transaccion.getId().getCodigo()).toUri();
//		return ResponseEntity.created(location).body(transaccion);
//	}
//
	@PostMapping("/varios")
	public ResponseEntity<?> ingresarVarios(@RequestBody List<HasSolicitudesExamenesDet> transacciones,
			HttpServletRequest request) {

		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				for (HasSolicitudesExamenesDet transaccion : transacciones) {
					fg.validar(transaccion, HasSolicitudesExamenesDet.SolicitudExamenDetCreation.class);
					fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesCreation.class);
					transaccion.setUbicacionIngreso(request.getRemoteAddr());

					Optional<HasListaExamenes> examen =	examenRepository.findById(transaccion.getHasIdExamen());
					if(!examen.isPresent() || examen.get().getEstado().equals(Globales.ESTADO_ANULADO)) {
						throw new DataIntegrityViolationException("Examen con código " +transaccion.getHasIdExamen()+" no existe");
					}
					Optional<HasSolicitudesExamenesCab> solicitudExamenCab =	cabRepository.findById(new HasSolicitudesExamenesCabPK(transaccion.getId().getHasSoCabCodigo(), transaccion.getId().getHasSoCabAgeLicencCodigo()));
					if(!solicitudExamenCab.isPresent() || solicitudExamenCab.get().getEstado().equals(Globales.ESTADO_ANULADO)) {
						throw new DataIntegrityViolationException("Cabecera de solicitud de examen con código " +transaccion.getId().getHasSoCabCodigo()+" con licenciatario "+ transaccion.getId().getHasSoCabAgeLicencCodigo()+" no existe");
					}

					Long id = fg.obtenerSecuenciaHas(transaccion.getId().getHasSoCabAgeLicencCodigo().intValue(), Globales.CODIGO_APLICACION,
							Globales.CODIGO_SECUENCIA_SOLICITUD_EXAMEN_DET);
					if (id == 0) {
						throw new DataIntegrityViolationException("Secuencia " + Globales.CODIGO_SECUENCIA_SOLICITUD_EXAMEN_DET
								+" con licenciatario "+transaccion.getId().getHasSoCabAgeLicencCodigo() + " para la aplicación " + Globales.CODIGO_APLICACION + " no existe");
					}
					transaccion.getId().setCodigo(id);
					if(repository.existsById(transaccion.getId())){
						throw new DataIntegrityViolationException(
								"Sub-examen con código " + id +" para el licenciatario "+transaccion.getId().getHasSoCabAgeLicencCodigo()+ " ya existe");
					}
					repository.save(transaccion);
				}
			}
		});

		return new ResponseEntity<>(transacciones, HttpStatus.CREATED);
	}

	@PutMapping
	public ResponseEntity<?> actualizar(@RequestBody HasSolicitudesExamenesDet transaccion, HttpServletRequest request) {
		fg.validar(transaccion, HasSolicitudesExamenesDet.SolicitudExamenDetUpdate.class);
		fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesUpdate.class);
		transaccion.setUbicacionModificacion(request.getRemoteAddr());


		if (!repository.existsById(
				new HasSolicitudesExamenesDetPK(transaccion.getId().getCodigo(), transaccion.getId().getHasSoCabCodigo(), transaccion.getId().getHasSoCabAgeLicencCodigo()))) {
			return ManejadorExcepciones.error(HttpStatus.NOT_FOUND, null,
					"Detalle de solicitud de examen con código " + transaccion.getId().getCodigo()+" para el licenciatario "+transaccion.getId().getHasSoCabAgeLicencCodigo()  + " no encontrado");
		}
		validacionesPut(transaccion);
		repository.save(transaccion);

		return new ResponseEntity<>("", HttpStatus.OK);
	}

	@PutMapping("/varios")
	public ResponseEntity<?> actualizarVarios(@RequestBody List<HasSolicitudesExamenesDet> transacciones,
			HttpServletRequest request) {
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				for (HasSolicitudesExamenesDet transaccion : transacciones) {
					fg.validar(transaccion, HasSolicitudesExamenesDet.SolicitudExamenDetUpdate.class);
					fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesUpdate.class);

					if (!repository.existsById(transaccion.getId())) {
						throw new NoResultException("Detalle de solicitud de examen con código " + transaccion.getId().getCodigo()+" para el licenciatario "+transaccion.getId().getHasSoCabAgeLicencCodigo()  + " no encontrado");
					}
					transaccion.setUbicacionModificacion(request.getRemoteAddr());
					validacionesPut(transaccion);
					repository.save(transaccion);
				}
			}
		});
		return new ResponseEntity<>(transacciones, HttpStatus.OK);
	}

	void validacionesPut(HasSolicitudesExamenesDet transaccion) {

		Optional<HasSolicitudesExamenesDet> solicitudExamenDet=repository.findById(transaccion.getId());

		if(transaccion.getNotas()==null || transaccion.getNotas().equals("")) {
			transaccion.setNotas(solicitudExamenDet.get().getNotas());
		}
		if(transaccion.getComentarios()==null || transaccion.getComentarios().equals("")) {
			transaccion.setComentarios(solicitudExamenDet.get().getComentarios());
		}
		if(transaccion.getHasIdExamen()==null || transaccion.getHasIdExamen()<=0) {
			transaccion.setHasIdExamen(solicitudExamenDet.get().getHasIdExamen());
		}
		if(transaccion.getDescripcion()==null || transaccion.getDescripcion().equals("")) {
			transaccion.setDescripcion(solicitudExamenDet.get().getDescripcion());
		}
		Optional<HasListaExamenes> examen =	examenRepository.findById(transaccion.getHasIdExamen());
		if(!examen.isPresent() || examen.get().getEstado().equals(Globales.ESTADO_ANULADO)) {
			throw new DataIntegrityViolationException("Examen con código " +transaccion.getHasIdExamen()+" no existe");
		}
	}
}
