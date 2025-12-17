package sasf.net.omapi.controller;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import sasf.net.omapi.model.has.HasMetodosPago;
import sasf.net.omapi.model.has.HasMetodosPago.MetodoPagoCreation;
import sasf.net.omapi.repository.has.HasMetodosPagoRepository;
import sasf.net.omapi.utils.EntidadCamposGenerales;
import sasf.net.omapi.utils.FuncionesGenerales;
import sasf.net.omapi.utils.Globales;

@RestController
@RequestMapping("/hasMetodosPago")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class HasMetodosPagoController {

	@Autowired
	private FuncionesGenerales fg;
	
	@Autowired
	private TransactionTemplate transactionTemplate;
	
	@Autowired
	private HasMetodosPagoRepository hasMetodosPagosRepository;
	
	@Operation(summary = "Consultar métodos de pago", description = "Permite consultar la lista de métodos de pago.")
	@GetMapping(path = "/{codigoLicenciatario}", produces = { MediaType.APPLICATION_JSON_VALUE })
	public List<?> consultar(@PathVariable Integer codigoLicenciatario,
			@RequestParam(required = false) String codigoOmni,
			@RequestParam(required = false) String descripcion) {

		return hasMetodosPagosRepository.buscarPorParametros(codigoLicenciatario, (codigoOmni== null )? null:codigoOmni.toUpperCase(),
				(descripcion== null )? null:descripcion.toUpperCase(),Globales.ESTADO_ANULADO);
	}
//	
//	@ApiOperation(value = "", authorizations = { @Authorization(value = "Autorización token módulo has") })
//	@GetMapping(path = "/{codigoLicenciatario}/{codigo}", produces = { MediaType.APPLICATION_JSON_VALUE })
//	public ResponseEntity<?> consultarPorId(@PathVariable Long codigoLicenciatario, @PathVariable Long codigo)
//			throws NotFoundException {
//
//		Optional<HasGrupos> grupo = repository.findById(new HasGruposPK(codigo, codigoLicenciatario));
//		if (!grupo.isPresent() || grupo.get().getEstado().equals(Globales.ESTADO_ANULADO)) {
//			throw new NoResultException("Grupo con código " + codigo +" y licenciatario "+codigoLicenciatario+ " no existe");
//		}
//
//		return new ResponseEntity<>(grupo.get(), HttpStatus.OK);
//	}
//	
	@Operation(summary = "Ingresar método de pago", description = "Permite ingresar métodos de pago.")
	@PostMapping
	public ResponseEntity<?> ingresar(@RequestBody HasMetodosPago transaccion,
			HttpServletRequest request) {

		fg.validar(transaccion, MetodoPagoCreation.class);
		fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesCreation.class);
		transaccion.setUbicacionIngreso(request.getRemoteAddr());

		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				
				Optional<HasMetodosPago> existePorCodigoOmni = hasMetodosPagosRepository.findByCodigoOmniAndEstadoAndIdAgeLicencCodigo(transaccion.getCodigoOmni(), Globales.ESTADO_ACTIVO, transaccion.getId().getAgeLicencCodigo());
				
				if (existePorCodigoOmni.isPresent()) {
					throw new DataIntegrityViolationException(
							"Método de pago con código omni " + transaccion.getCodigoOmni() +" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()+ " ya existe");
				}
				
				Long id = fg.obtenerSecuenciaHas(transaccion.getId().getAgeLicencCodigo().intValue(), Globales.CODIGO_APLICACION,
						Globales.CODIGO_SECUENCIA_METODOS_PAGO);
				if (id == 0) {
					throw new DataIntegrityViolationException("Secuencia " + Globales.CODIGO_SECUENCIA_METODOS_PAGO
							+" con licenciatario "+transaccion.getId().getAgeLicencCodigo() + " para la aplicación " + Globales.CODIGO_APLICACION + " no existe");
				}
				transaccion.getId().setCodigo(id);
				if(hasMetodosPagosRepository.existsById(transaccion.getId())){
					throw new DataIntegrityViolationException(
							"Método de pago con código " + id +" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()+ " ya existe");
				}
				
				hasMetodosPagosRepository.save(transaccion);
			}
		});

		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{codigoLicenciatario}/{id}")
				.buildAndExpand(transaccion.getId().getAgeLicencCodigo(), transaccion.getId().getCodigo()).toUri();
		return ResponseEntity.created(location).body(transaccion);
	}
//
//	@ApiOperation(value = "", authorizations = { @Authorization(value = "Autorización token módulo has") })
//	@PostMapping("/varios")
//	public ResponseEntity<?> ingresarVarios(@RequestBody List<HasGrupos> transacciones,
//			HttpServletRequest request) {
//
//		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
//			@Override
//			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
//				for (HasGrupos transaccion : transacciones) {
//					fg.validar(transaccion, HasGrupos.GrupoCreation.class);
//					fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesCreation.class);
//					transaccion.setUbicacionIngreso(request.getRemoteAddr());
//
//
//
//					Long id = fg.obtenerSecuencia(transaccion.getId().getAgeLicencCodigo().intValue(), Globales.CODIGO_APLICACION,
//							Globales.CODIGO_SECUENCIA_GRUPO);
//					if (id == 0) {
//						throw new DataIntegrityViolationException("Secuencia " + Globales.CODIGO_SECUENCIA_GRUPO
//								+" con licenciatario "+transaccion.getId().getAgeLicencCodigo() + " para la aplicación " + Globales.CODIGO_APLICACION + " no existe");
//					}
//					transaccion.getId().setCodigo(id);
//					if(repository.existsById(transaccion.getId())){
//						throw new DataIntegrityViolationException(
//								"Grupo con código " + id +" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()+ " ya existe");
//					}
//					repository.save(transaccion);
//				}
//			}
//		});
//
//		return new ResponseEntity<>(transacciones, HttpStatus.CREATED);
//	}
//
//	@ApiOperation(value = "", authorizations = { @Authorization(value = "Autorización token módulo has") })
//	@PutMapping
//	public ResponseEntity<?> actualizar(@RequestBody HasGrupos transaccion, HttpServletRequest request) {
//		fg.validar(transaccion, HasGrupos.GrupoUpdate.class);
//		fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesUpdate.class);
//		transaccion.setUbicacionModificacion(request.getRemoteAddr());
//
//
//		if (!repository.existsById(
//				new HasGruposPK(transaccion.getId().getCodigo(), transaccion.getId().getAgeLicencCodigo()))) {
//			return ManejadorExcepciones.error(HttpStatus.NOT_FOUND, null,
//					"Grupo con código " + transaccion.getId().getCodigo()+" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()  + " no encontrado");
//		}
//		validacionesPut(transaccion);
//		repository.save(transaccion);
//
//		return new ResponseEntity<>("", HttpStatus.OK);
//	}
//
//	@ApiOperation(value = "", authorizations = { @Authorization(value = "Autorización token módulo has") })
//	@PutMapping("/varios")
//	public ResponseEntity<?> actualizarVarios(@RequestBody List<HasGrupos> transacciones,
//			HttpServletRequest request) {
//		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
//			@Override
//			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
//				for (HasGrupos transaccion : transacciones) {
//					fg.validar(transaccion, HasGrupos.GrupoUpdate.class);
//					fg.validar(transaccion, EntidadCamposGenerales.CamposGeneralesUpdate.class);
//
//					if (!repository.existsById(transaccion.getId())) {
//						throw new NoResultException("Grupo con código " + transaccion.getId().getCodigo()+" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()  + " no encontrado");
//					}
//					transaccion.setUbicacionModificacion(request.getRemoteAddr());
//					validacionesPut(transaccion);
//					repository.save(transaccion);
//				}
//			}
//		});
//		return new ResponseEntity<>(transacciones, HttpStatus.OK);
//	}
//
	
//	void validacionesPost(HasMetodosPago transaccion) {
//		
//		Optional<HasMetodosPago> existePorCodigoOmni = hasMetodosPagosRepository.findByCodigoOmniAndEstadoAndIdAgeLicencCodigo(transaccion.getCodigoOmni(), Globales.ESTADO_ACTIVO, transaccion.getId().getAgeLicencCodigo());
//		
//		if (existePorCodigoOmni.isPresent()) {
//			throw new DataIntegrityViolationException(
//					"Método de pago con código omni" + transaccion.getCodigoOmni() +" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()+ " ya existe");
//		}
//		
//		Long id = fg.obtenerSecuencia(transaccion.getId().getAgeLicencCodigo().intValue(), Globales.CODIGO_APLICACION,
//				Globales.CODIGO_SECUENCIA_METODOS_PAGO);
//		if (id == 0) {
//			throw new DataIntegrityViolationException("Secuencia " + Globales.CODIGO_SECUENCIA_METODOS_PAGO
//					+" con licenciatario "+transaccion.getId().getAgeLicencCodigo() + " para la aplicación " + Globales.CODIGO_APLICACION + " no existe");
//		}
//		transaccion.getId().setCodigo(id);
//		if(hasMetodosPagosRepository.existsById(transaccion.getId())){
//			throw new DataIntegrityViolationException(
//					"Método de pago con código " + id +" para el licenciatario "+transaccion.getId().getAgeLicencCodigo()+ " ya existe");
//		}
//	}
	
//	void validacionesPut(HasGrupos transaccion) {
//
//		Optional<HasGrupos> grupo=repository.findById(transaccion.getId());
//
//		if(transaccion.getNombre()==null || transaccion.getNombre().equals("")) {
//			transaccion.setNombre(grupo.get().getNombre());
//		}
//		if(transaccion.getDescripcion()==null || transaccion.getDescripcion().equals("")) {
//			transaccion.setDescripcion(grupo.get().getDescripcion());
//		}
//	}
}
