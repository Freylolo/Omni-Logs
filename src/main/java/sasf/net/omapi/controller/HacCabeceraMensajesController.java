package sasf.net.omapi.controller;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import sasf.net.omapi.model.hac.HacCabeceraMensajes;
import sasf.net.omapi.repository.hac.HacCabeceraMensajesRepository;
import sasf.net.omapi.utils.FuncionesGenerales;
import sasf.net.omapi.utils.Globales;

@RestController
@RequestMapping("/hacCabeceraMensajes")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class HacCabeceraMensajesController {

	@Autowired
	private FuncionesGenerales fg;

	@Autowired
	private HacCabeceraMensajesRepository repository;

	@Operation(summary = "")
	@GetMapping(path = "/cabeceraChat/{codigoLicenciatario}", produces = { MediaType.APPLICATION_JSON_VALUE })
	public List<?> obtenerCabeceraChatPorRangoFecha(@PathVariable Integer codigoLicenciatario,
			@RequestParam(value = "fechaDesde", required = false) @DateTimeFormat(pattern = "yyyy-MM-d") LocalDate fechaDesde,
			@RequestParam(value = "fechaHasta", required = false) @DateTimeFormat(pattern = "yyyy-MM-d") LocalDate fechaHasta,
			HttpServletRequest request) {

		ZoneId defaultZoneId = ZoneId.systemDefault();
		Date fd = null;
		Date fh = null;
		if (fechaDesde != null && fechaHasta != null) {
			
			
			if(fechaDesde!=null) {
				fd = Date.from(fechaDesde.atStartOfDay(defaultZoneId).toInstant());
			 }

			if (fechaHasta != null) {
				fh = Date.from(fechaHasta.atStartOfDay(defaultZoneId).toInstant());
				Calendar c = Calendar.getInstance(TimeZone.getTimeZone("America/Guayaquil"));
				c.setTime(fh);
				c.add(Calendar.DATE, 1);
				fh = c.getTime();
			}
		}
		
		

		List<HacCabeceraMensajes> cabecera = repository.buscarUltimaConversacionFechas(codigoLicenciatario, fd, fh,
				null, Globales.ESTADO_ANULADO);

		List<Long> codigosPacientes = cabecera.stream().map(HacCabeceraMensajes::getHagPacienCodigo).distinct()
				.collect(Collectors.toList());

		List<HacCabeceraMensajes> cabeceraSalidas = new ArrayList<HacCabeceraMensajes>();
		for (Long codPaciente : codigosPacientes) {

			Map<Long, HacCabeceraMensajes> masActualPorPaciente = cabecera.stream()
					.collect(Collectors.toMap(HacCabeceraMensajes::getHagPacienCodigo, Function.identity(), 
							(msg1, msg2) -> msg1.getFecha().after(msg2.getFecha()) ? msg1 : msg2 
					));
			HacCabeceraMensajes cabeceraT =  masActualPorPaciente.get(codPaciente);

			if (cabeceraT != null) {
				JSONArray joArr = fg.getPacienteJSON(codPaciente, codigoLicenciatario, request);

				if (joArr.length() == 1) {
					JSONObject jo = joArr.getJSONObject(0);
					String nombre = "";
					if (jo.has("primerNombre")) {
						if (!jo.isNull("primerNombre")) {
							nombre = nombre + jo.getString("primerNombre") + " ";
						}
					}
					if (jo.has("apellidoPaterno")) {
						if (!jo.isNull("apellidoPaterno")) {
							nombre = nombre + jo.getString("apellidoPaterno");
						}
					}
					cabeceraT.setNombrePaciente(nombre);
					if (jo.has("numeroIdentificacion")) {
						if (!jo.isNull("numeroIdentificacion")) {
							cabeceraT.setCedulaPaciente(jo.getString("numeroIdentificacion"));
						}
					}
				}
				cabeceraSalidas.add(cabeceraT);
			}
		}
		return cabeceraSalidas;

	}

}
