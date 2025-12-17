package sasf.net.omapi.repository.has;


import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sasf.net.omapi.model.has.HasPagos;
import sasf.net.omapi.model.has.HasPagosPK;


public interface HasPagosRepository extends JpaRepository<HasPagos, HasPagosPK> {
		@Query("SELECT h From HasPagos h "
			+ "WHERE (h.estado<>:estadoAnulado) "
			+ "AND (h.id.ageLicencCodigo =:ageLicencCodigo) "
			+ "AND (:codigo is  null or h.id.codigo=:codigo) "
			+ "AND (:observacion is  null or UPPER(h.observacion) like %:observacion%) "
			+ "AND (:referencia is  null or UPPER(h.referencia) like %:referencia%) "
			+ "AND (:estadoPago is  null or h.estadoPago=:estadoPago) "
			+ "AND (:hagPacienCodigo is  null or h.hagPacienCodigo=:hagPacienCodigo) "
			+ "AND (:hagPacienLicencCodigo is  null or h.hagPacienLicencCodigo=:hagPacienLicencCodigo) "
			+ "AND (:hasAgendaLicencCodigo is  null or h.hasAgendaLicencCodigo=:hasAgendaLicencCodigo) "
			+ "AND (:hasAgendaCodigo is  null or h.hasAgendaCodigo=:hasAgendaCodigo) "
			+ "AND (cast(:fechaDesde as timestamp) is null or h.fechaPago >= :fechaDesde) "
			+ "AND (cast(:fechaHasta as timestamp) is null or h.fechaPago < :fechaHasta) "
			+ "ORDER BY h.id.codigo DESC "
			)
	public List<HasPagos> buscarPorParametros(
			@Param("ageLicencCodigo")Integer ageLicencCodigo,
			@Param("codigo")Long codigo,
			@Param("observacion") String observacion,
			@Param("referencia") String referencia,
			@Param("estadoPago") String estadoPago,
			@Param("hagPacienCodigo") Long hagPacienCodigo,
			@Param("hagPacienLicencCodigo")Integer hagPacienLicencCodigo,
			@Param("hasAgendaCodigo") Long hasAgendaCodigo,
			@Param("hasAgendaLicencCodigo")Integer hasAgendaLicencCodigo,
			@Param("fechaDesde") Date fechaDesde,
			@Param("fechaHasta") Date fechaHasta,
			@Param("estadoAnulado") String estadoAnulado
			);
		@Query("SELECT h From HasPagos h "
			+ "WHERE (h.estado<>:estadoAnulado) "
			+ "AND (h.id.ageLicencCodigo =:ageLicencCodigo) "
			+ "AND (:codigo is  null or h.id.codigo=:codigo) "
			+ "AND (:observacion is  null or UPPER(h.observacion) like %:observacion%) "
			+ "AND (:referencia is  null or UPPER(h.referencia) like %:referencia%) "
			+ "AND (:estadoPago is  null or h.estadoPago=:estadoPago) "
			+ "AND (:hagPacienCodigo is  null or h.hagPacienCodigo=:hagPacienCodigo) "
			+ "AND (:hagPacienLicencCodigo is  null or h.hagPacienLicencCodigo=:hagPacienLicencCodigo) "
			+ "AND (:hasAgendaLicencCodigo is  null or h.hasAgendaLicencCodigo=:hasAgendaLicencCodigo) "
			+ "AND (:hasAgendaCodigo is  null or h.hasAgendaCodigo=:hasAgendaCodigo) "
			+ "AND (cast(:fechaDesde as timestamp) is null or h.fechaPago >= :fechaDesde) "
			+ "AND (cast(:fechaHasta as timestamp) is null or h.fechaPago < :fechaHasta) "
			+ "ORDER BY h.id.codigo DESC "
			)
	public Page<HasPagos> buscarPorParametrosPage(
			@Param("ageLicencCodigo")Integer ageLicencCodigo,
			@Param("codigo")Long codigo,
			@Param("observacion") String observacion,
			@Param("referencia") String referencia,
			@Param("estadoPago") String estadoPago,
			@Param("hagPacienCodigo") Long hagPacienCodigo,
			@Param("hagPacienLicencCodigo")Integer hagPacienLicencCodigo,
			@Param("hasAgendaCodigo") Long hasAgendaCodigo,
			@Param("hasAgendaLicencCodigo")Integer hasAgendaLicencCodigo,
			@Param("fechaDesde") Date fechaDesde,
			@Param("fechaHasta") Date fechaHasta,
			@Param("estadoAnulado") String estadoAnulado,
			Pageable pageable
			);
}
