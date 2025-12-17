package sasf.net.omapi.controller;

import java.net.URI;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import sasf.net.omapi.model.has.HasPagosLogs;
import sasf.net.omapi.model.has.HasPagosLogs.PagoLogCreation;
import sasf.net.omapi.repository.has.HasPagosLogsRepository;
import sasf.net.omapi.utils.EntidadCamposGeneralesNew;
import sasf.net.omapi.utils.FuncionesGenerales;
import sasf.net.omapi.utils.Globales;

@RestController
@RequestMapping("/hasPagosLogs")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class HasPagosLogsController {

	@Autowired
	private FuncionesGenerales fg;

	@Autowired
	private HasPagosLogsRepository hasPagosLogsRepository;

	@Autowired
	private TransactionTemplate transactionTemplate;

	@PostMapping
	public ResponseEntity<?> ingresar(@RequestBody HasPagosLogs transaccion, HttpServletRequest request) {

		fg.validar(transaccion, PagoLogCreation.class);
		fg.validar(transaccion, EntidadCamposGeneralesNew.CamposGeneralesCreation.class);

		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			public void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				Integer id = fg.obtenerSecuenciaPrimaria(Globales.CODIGO_SECUENCIA_PAGOS_LOGS);
				if (id == 0) {
					throw new DataIntegrityViolationException(
							"Secuencia primaria " + Globales.CODIGO_SECUENCIA_PAGOS_LOGS + " no existe");
				}

				if (hasPagosLogsRepository.existsById(id)) {
					throw new DataIntegrityViolationException("Seguro con código " + id + " ya existe");
				}

				transaccion.setCodigo(id);
				hasPagosLogsRepository.save(transaccion);
			}
		});

		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{codigo}")
				.buildAndExpand(transaccion.getCodigo(), transaccion.getCodigo()).toUri();
		return ResponseEntity.created(location).build();
	}
}
