package sasf.net.omapi.repository.has;


import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sasf.net.omapi.model.has.HasAgendas;
import sasf.net.omapi.model.has.HasAgendasPK;
import sasf.net.omapi.utils.Globales;

public interface HasAgendasRepository extends JpaRepository<HasAgendas, HasAgendasPK> {
	
	
	@Query(nativeQuery = true ,value ="SELECT * FROM "+Globales.SCHEMA+".has_agendas h "
			+ "WHERE (h.estado <> :estadoAnulado) "
			+ "AND (h.age_licenc_codigo =:ageLicencCodigo) "
			+ "AND (cast(:fechaHasta as timestamp) is null or cast(h.fecha as date)+cast(h.hora as time) < :fechaHasta) "
			+ "AND (cast(:fechaDesde as timestamp) is null or cast(h.fecha as date)+(cast(h.hora as time)+(h.duracion * interval '1 minute')) > :fechaDesde) "
			+ "AND h.estado_agenda<> :agendaCancelada "
			+ "ORDER BY h.codigo DESC "
			)
	public List<HasAgendas> buscarColisionFechas(
			@Param("ageLicencCodigo")Integer ageLicencCodigo,
			@Param("fechaDesde")Date fechaDesde,
			@Param("fechaHasta")Date fechaHasta,
			@Param("estadoAnulado") String estadoAnulado,
			@Param("agendaCancelada") String agendaCancelada
			);
	
	@Query(nativeQuery = true ,value ="SELECT * FROM "+Globales.SCHEMA+".has_agendas h "
			+ "WHERE (h.estado <> :estadoAnulado) "
			+ "AND (h.age_licenc_codigo =:ageLicencCodigo) "
			+ "AND ((:hagEquMeCodigo is null) OR (h.hag_equ_me_codigo = :hagEquMeCodigo)) "
			+ "AND ((:hagEquMeLicencCodigo is null) OR (h.hag_equ_me_licenc_codigo = :hagEquMeLicencCodigo)) "
			+ "AND (cast(:fechaHasta as timestamp) is null or cast(h.fecha as date)+cast(h.hora as time) < :fechaHasta) "
			+ "AND (cast(:fechaDesde as timestamp) is null or cast(h.fecha as date)+(cast(h.hora as time)+(h.duracion * interval '1 minute')) > :fechaDesde) "
			+ "AND h.estado_agenda<> :agendaCancelada "
			+ "ORDER BY h.codigo DESC "
			)
	public List<HasAgendas> buscarColisionFechasEquMed(
			@Param("ageLicencCodigo")Integer ageLicencCodigo,
			@Param("hagEquMeCodigo")Long hagEquMeCodigo,
			@Param("hagEquMeLicencCodigo")Integer hagEquMeLicencCodigo,
			@Param("fechaDesde")Date fechaDesde,
			@Param("fechaHasta")Date fechaHasta,
			@Param("estadoAnulado") String estadoAnulado,
			@Param("agendaCancelada") String agendaCancelada
			);
	
}
