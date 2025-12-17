package sasf.net.omapi.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;
import java.util.Set;

import javax.activation.DataSource;
import javax.mail.MessagingException;
//import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import javax.persistence.NoResultException;
import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import org.hibernate.exception.DataException;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import sasf.net.omapi.model.age.AgeLicenciatariosAplicaSecu;
import sasf.net.omapi.model.age.AgeSecuenciasPrimaria;
import sasf.net.omapi.model.has.HasAgendas;
import sasf.net.omapi.model.has.HasLicenciatariosAplicaSecu;
import sasf.net.omapi.repository.age.AgeLicenciatariosAplicaSecuRepository;
import sasf.net.omapi.repository.age.AgeSecuenciasPrimariasRepository;
import sasf.net.omapi.repository.has.HasLicenciatariosAplicaSecuRepository;

@Service
public class FuncionesGenerales {

	@Autowired
	private AgeLicenciatariosAplicaSecuRepository ageLicenciatariosAplicaSecuRepository;
	@Autowired
	private AgeSecuenciasPrimariasRepository ageSecuenciasPrimariasRepository;
	@Autowired
	private HasLicenciatariosAplicaSecuRepository hasLicenciatariosAplicaSecuRepository;
	@Autowired
	private JavaMailSender mailSender;
	@Value("${spring.mail.username}")
	private String correoFrom;

	@Value("${hag.baseUrl}")
	private String hagBaseUrl;

	public void enviarEmail(String email, String mensaje, String asunto) {
		System.out.println(email);

		mailSender.send(new MimeMessagePreparator() {
			public void prepare(MimeMessage mimeMessage) throws MessagingException {
				MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");
				message.setFrom(correoFrom);
				message.setTo(email);
				message.setSubject(asunto);
				message.setText(
						"<div style=\"margin:10px 30px;display:inline-block;width:850px;text-align: justify;\"><img src='cid:header'><br><br>"
								+ mensaje + "<br><br><img src='cid:trailer'></div>",
						true);
				message.addInline("header", new ClassPathResource("HEADERMAILING(850X135).jpg"));
				message.addInline("trailer", new ClassPathResource("HEADERINFERIOR(850X135).jpg"));
			}
		});

	}

	public void enviarEmailConPagoAdjunto(String email, String mensaje, String asunto, DataSource adjunto) {
		System.out.println(email);

		mailSender.send(new MimeMessagePreparator() {
			public void prepare(MimeMessage mimeMessage) throws MessagingException {
				MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");
				message.setFrom(correoFrom);
				message.setTo(email);
				message.setSubject(asunto);
				message.setText(
						"<div style=\"margin:10px 30px;display:inline-block;width:850px;text-align: justify;\"><img src='cid:header'><br><br>"
								+ mensaje + "<br><br><img src='cid:trailer'></div>",
						true);
				message.addInline("header", new ClassPathResource("HEADERMAILING(850X135).jpg"));
				message.addInline("trailer", new ClassPathResource("HEADERINFERIOR(850X135).jpg"));
				if (adjunto != null) {
					message.addAttachment("detalle_de_pago", adjunto);
				}
			}
		});

	}

	public void enviarEmail(String email, String mensaje, String asunto, String tipo, List<DataSource> attachment) {

		mailSender.send(new MimeMessagePreparator() {
			@Override
			public void prepare(MimeMessage mimeMessage) throws MessagingException {
				MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");
				message.setFrom(correoFrom);
				message.setTo(email);
				message.setSubject(asunto);

				message.setText(
						"<div style=\"margin:10px 30px;display:inline-block;width:850px;text-align: justify;\"><img src='cid:header'><br><br>"
								+ mensaje + "<br><br><img src='cid:trailer'></div>",
						true);
				if (tipo != null) {
					if (tipo.equals(Globales.SOLICITUD_MEDICA_HISTORIA)) {
						message.addInline("header",
								new ClassPathResource("SOLICITUDHISTORIACLINICA-SUPERIOR(850X135).jpg"));
					} else if (tipo.equals(Globales.SOLICITUD_EXAMEN_LABORATORIO)
							|| tipo.equals(Globales.SOLICITUD_MEDICA_LABORATORIO)) {
						message.addInline("header",
								new ClassPathResource("SOLICITUDLABORATORIO-SUPERIOR(850X135).jpg"));
					} else {
						message.addInline("header", new ClassPathResource("SOLICITUDIMAGENES-SUPERIOR(850X135).jpg"));
					}
				} else {
					message.addInline("header", new ClassPathResource("HEADERMAILING(850X135).jpg"));
				}
				message.addInline("trailer", new ClassPathResource("HEADERINFERIOR(850X135).jpg"));
				if (attachment != null) {
					ListIterator<DataSource> iter = attachment.listIterator();
					while (iter.hasNext()) {
						DataSource att = iter.next();
						message.addAttachment(att.getName(), att);
					}
				}
			}
		});
	}

	public void enviarEmailPago(String email,String mensaje,String asunto, DataSource attachment) {

        mailSender.send(new MimeMessagePreparator() {
        	   @Override
			public void prepare(MimeMessage mimeMessage) throws MessagingException {
        	     MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        	     message.setFrom(correoFrom);
        	     message.setTo(email);
        	     message.setSubject(asunto);

        	     message.setText("<div style=\"margin:10px 30px;display:inline-block;width:850px;text-align: justify;\"><img src='cid:header'><br><br>"+mensaje +"<br><br><img src='cid:trailer'></div>", true);
        	     message.addAttachment("detallePago.pdf",attachment);
        	     message.addInline("header", new ClassPathResource("HEADERMAILING(850X135).jpg"));
        	     message.addInline("trailer", new ClassPathResource("HEADERINFERIOR(850X135).jpg"));

        	   }
        	 });
    }
	
	public Long obtenerSecuencia(Integer codigoLicenciatario, Integer codigoAplicacion, Integer codigoSecuencia) {
		if (codigoLicenciatario == null || codigoLicenciatario == 0) {
			return 0l;
		}
		if (codigoSecuencia == null || codigoSecuencia == 0) {
			return 0l;
		}
		AgeLicenciatariosAplicaSecu ageLicenciatariosAplicaSecu = ageLicenciatariosAplicaSecuRepository
				.consultarPorSecuencia(codigoLicenciatario, codigoAplicacion, codigoSecuencia);

		if (ageLicenciatariosAplicaSecu == null
				|| ageLicenciatariosAplicaSecu.getEstado().equals(Globales.ESTADO_ANULADO)) {
			return 0l;
		}
		Long id = 0l;
		if (ageLicenciatariosAplicaSecu.getValorInicial() > ageLicenciatariosAplicaSecu.getValorActual()) {
			id = ageLicenciatariosAplicaSecu.getValorInicial();
		} else {
			id = ageLicenciatariosAplicaSecu.getValorActual() + ageLicenciatariosAplicaSecu.getIncrementaEn();
		}
		ageLicenciatariosAplicaSecu.setValorActual(id);
		ageLicenciatariosAplicaSecuRepository.save(ageLicenciatariosAplicaSecu);
		return id;
	}

	public Long obtenerSecuenciaHas(Integer codigoLicenciatario, Integer codigoAplicacion, Integer codigoSecuencia) {
		if (codigoLicenciatario == null || codigoLicenciatario == 0 || codigoSecuencia == null
				|| codigoSecuencia == 0) {
			return 0l;
		}
		HasLicenciatariosAplicaSecu hasLicenciatariosAplicaSecu = hasLicenciatariosAplicaSecuRepository
				.consultarPorSecuencia(codigoLicenciatario, codigoAplicacion, codigoSecuencia);

		if (hasLicenciatariosAplicaSecu == null
				|| hasLicenciatariosAplicaSecu.getEstado().equals(Globales.ESTADO_ANULADO)) {
			return 0l;
		}
		Long id = 0l;
		if (hasLicenciatariosAplicaSecu.getValorInicial() > hasLicenciatariosAplicaSecu.getValorActual()) {
			id = hasLicenciatariosAplicaSecu.getValorInicial();
		} else {
			id = hasLicenciatariosAplicaSecu.getValorActual() + hasLicenciatariosAplicaSecu.getIncrementaEn();
		}
		hasLicenciatariosAplicaSecu.setValorActual(id);
		hasLicenciatariosAplicaSecuRepository.save(hasLicenciatariosAplicaSecu);
		return id;
	}

	public Integer obtenerSecuenciaPrimaria(Integer codigoSecuencia) {
		if (codigoSecuencia == null || codigoSecuencia == 0) {
			return 0;
		}
		Optional<AgeSecuenciasPrimaria> ageSecuenciasPrimaria = ageSecuenciasPrimariasRepository
				.findById(codigoSecuencia);

		if (!ageSecuenciasPrimaria.isPresent()
				|| ageSecuenciasPrimaria.get().getEstado().equals(Globales.ESTADO_ANULADO)) {
			return 0;
		}
		Integer id = 0;
		if (ageSecuenciasPrimaria.get().getValorInicial() > ageSecuenciasPrimaria.get().getValorActual()) {
			id = ageSecuenciasPrimaria.get().getValorInicial();
		} else {
			id = ageSecuenciasPrimaria.get().getValorActual() + ageSecuenciasPrimaria.get().getIncrementaEn();
		}
		ageSecuenciasPrimaria.get().setValorActual(id);
		ageSecuenciasPrimariasRepository.save(ageSecuenciasPrimaria.get());
		return id;
	}

	public void validar(Object objeto, Class<?> group) {
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<Object>> violations = validator.validate(objeto, group);
		if (!violations.isEmpty()) {
			List<String> errores = new ArrayList<String>();
			for (ConstraintViolation<Object> violation : violations) {
				errores.add(violation.getMessage());
			}
			throw new DataException(errores.toString(), null);
		}
	}

	public JSONArray getHagEquMedJSON(HasAgendas agenda, HttpServletRequest request) {
		try {
			RestTemplate restTemplate = new RestTemplate();
			UriComponentsBuilder builder = UriComponentsBuilder
					.fromHttpUrl(hagBaseUrl + "/hagEquiposMedicos/" + agenda.getHagEquMeLicencCodigo())
					.queryParam("codigo", agenda.getHagEquMeCodigo());

			HttpEntity<String> result = restTemplate.exchange(builder.toUriString(), HttpMethod.GET,
					asignacionHeaderHttp(request), String.class);
			JSONArray joArr = new JSONArray(result.getBody());
			if (joArr.length() > 1) {
				throw new DataIntegrityViolationException("Equipo médico con código  " + agenda.getHagEquMeCodigo()
						+ " con licenciatario " + agenda.getHagEquMeLicencCodigo() + " tiene mas de un registro.");
			}
			if (joArr.length() == 0) {
				return new JSONArray();
			}

			return joArr;
		} catch (Exception e) {
			e.printStackTrace();
			return new JSONArray();
		}
	}

	private HttpEntity asignacionHeaderHttp(HttpServletRequest request) {
		// TODO Auto-generated method stub
		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.set("Authorization", request.getHeader("Authorization"));
		return new HttpEntity<>("parameters", headers);
		// throw new UnsupportedOperationException("Unimplemented method
		// 'asignacionHeaderHttp'");
	}

	public JSONArray getPacienteJSON(Long hagPacienCodigo, Integer hagPacienLicencCodigo, HttpServletRequest request) {
		try {
			RestTemplate restTemplate = new RestTemplate();
			UriComponentsBuilder builder = UriComponentsBuilder
					.fromHttpUrl(hagBaseUrl + "/hagPacientes/" + hagPacienLicencCodigo)
					.queryParam("codigo", hagPacienCodigo);

			HttpEntity<String> result = restTemplate.exchange(builder.toUriString(), HttpMethod.GET,
					asignacionHeaderHttp(request), String.class);
			JSONArray joArr = new JSONArray(result.getBody());
			if (joArr.length() > 1) {
				throw new DataIntegrityViolationException("Paciente con código  " + hagPacienCodigo
						+ " y licenciatario " + hagPacienLicencCodigo + " tiene mas de un registro.");
			}
			if (joArr.length() == 0) {
				return new JSONArray();
			}

			return joArr;
		} catch (Exception e) {
			e.printStackTrace();
			return new JSONArray();
		}
	}

	public JSONArray getColaboradorJSON(Long hagColaboCodigo, Integer hagColaboLicencCodigo,
			HttpServletRequest request) {
		try {
			RestTemplate restTemplate = new RestTemplate();
			UriComponentsBuilder builder = UriComponentsBuilder
					.fromHttpUrl(hagBaseUrl + "/hagColaboradores/" + hagColaboLicencCodigo)
					.queryParam("codigo", hagColaboCodigo);

			HttpEntity<String> result = restTemplate.exchange(builder.toUriString(), HttpMethod.GET,
					asignacionHeaderHttp(request), String.class);
			JSONArray joArr = new JSONArray(result.getBody());
			if (joArr.length() > 1) {
				throw new DataIntegrityViolationException("Colaborador con código  " + hagColaboCodigo
						+ " y licenciatario " + hagColaboLicencCodigo + " tiene mas de un registro.");
			}
			if (joArr.length() == 0) {
				return new JSONArray();
			}

			return joArr;
		} catch (Exception e) {
			e.printStackTrace();
			return new JSONArray();
		}
	}

	public String obtenerCorreoLaboratorioMedico(Long codigoLicenciatario, HttpServletRequest request) {
		try {
			RestTemplate restTemplate = new RestTemplate();
			UriComponentsBuilder builder = UriComponentsBuilder
					.fromHttpUrl(hagBaseUrl + "/hagParametrosGenerales/" + codigoLicenciatario)
					.queryParam("codigo", Globales.CODIGO_CORREO_LABORATORIO_MEDICO);

			HttpHeaders headers = new HttpHeaders();
			headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.set("Authorization", request.getHeader("Authorization"));
			HttpEntity<String> headerStr = new HttpEntity<>("parameters", headers);

			HttpEntity<String> result = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, headerStr,
					String.class);
			JSONArray joArr = new JSONArray(result.getBody());
			if (joArr.length() < 1) {
				throw new NoResultException("No se ha configurado el correo administrativo");
			}
			JSONObject jo = joArr.getJSONObject(0);
			String correo = "";
			if (jo.has("valor")) {
				if (!jo.isNull("valor")) {
					correo = jo.getString("valor");
				}
			}
			return correo;
		} catch (Exception e) {
			e.printStackTrace();
			return "";
		}
	}

	public String obtenerCorreoImagenesMedico(Long codigoLicenciatario, HttpServletRequest request) {
		try {
			RestTemplate restTemplate = new RestTemplate();
			UriComponentsBuilder builder = UriComponentsBuilder
					.fromHttpUrl(hagBaseUrl + "/hagParametrosGenerales/" + codigoLicenciatario)
					.queryParam("codigo", Globales.CODIGO_CORREO_IMAGENES_MEDICO);

			HttpHeaders headers = new HttpHeaders();
			headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.set("Authorization", request.getHeader("Authorization"));
			HttpEntity<String> headerStr = new HttpEntity<>("parameters", headers);

			HttpEntity<String> result = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, headerStr,
					String.class);
			JSONArray joArr = new JSONArray(result.getBody());
			if (joArr.length() < 1) {
				throw new NoResultException("No se ha configurado el correo administrativo");
			}
			JSONObject jo = joArr.getJSONObject(0);
			String correo = "";
			if (jo.has("valor")) {
				if (!jo.isNull("valor")) {
					correo = jo.getString("valor");
				}
			}
			return correo;
		} catch (Exception e) {
			e.printStackTrace();
			return "";
		}
	}

	/*
	 * public String validarIngreso(Object o) { Class<?> object = o.getClass();
	 * 
	 * try { Field field = object.getField("estado"); if(field != null) { return "";
	 * } return "";
	 * 
	 * } catch (NoSuchFieldException e) { // TODO Auto-generated catch block
	 * e.printStackTrace(); return e.getMessage(); } catch (SecurityException e) {
	 * // TODO Auto-generated catch block e.printStackTrace(); return
	 * e.getMessage(); }
	 * 
	 * }
	 */

}
