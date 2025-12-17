package sasf.net.omapi.controller;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import sasf.net.omapi.repository.has.HasListaExamenesRepository;
import sasf.net.omapi.utils.Globales;

@RestController
@RequestMapping("/hasListaExamenes")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class HasListaExamenesController {

	@Autowired
	private HasListaExamenesRepository repository;
	
	
	@Operation(summary = "Consultar lista de examenes", description = "Permite consultar la lista de examenes")
	@GetMapping(produces = { MediaType.APPLICATION_JSON_VALUE })
	public List<?> consultar(
			@RequestParam(name = "id", required = false) Long id,
			@RequestParam(value = "tipo", required = false)Integer tipo,
			@RequestParam(value = "itemId", required = false) Integer itemId,
			@RequestParam(value = "padreId", required = false) Integer padreId,
			@RequestParam(value = "nivel", required = false) Integer nivel,
			@RequestParam(value = "orden", required = false) Integer orden,
			@RequestParam(name = "lado", required = false) Integer lado,
			@RequestParam(name = "eleccion", required = false) Integer eleccion,
			HttpServletRequest request) {

		return repository.buscarPorParametros(id,tipo,itemId,padreId,nivel,orden,lado,eleccion,Globales.ESTADO_ANULADO);
	}
}
