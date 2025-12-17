package sasf.net.omapi.repository.hac;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sasf.net.omapi.model.hac.HacCabeceraMensajes;
import sasf.net.omapi.model.hac.HacCabeceraMensajesPK;



public interface HacCabeceraMensajesRepository extends JpaRepository<HacCabeceraMensajes,HacCabeceraMensajesPK> {

	@Query("SELECT h.hagPacienCodigo FROM HacCabeceraMensajes h "
			+ "where h.estado <> :estadoAnulado "
			+ "AND h.id.ageLicencCodigo = :codigoLicenciatario "
			+ "AND (h.hagPacienLicencCodigo=:codigoLicenciatario) "
			+ "GROUP BY h.hagPacienCodigo order by h.hagPacienCodigo "
			)
	public List<Long> obtenerListaPacientes(
			@Param("codigoLicenciatario") Integer codigoLicenciatario,
			@Param("estadoAnulado") String estadoAnulado
			);
	

	
	@Query("SELECT h FROM HacCabeceraMensajes h "
			+ "where h.estado <> :estadoAnulado "
			+ "AND (h.id.ageLicencCodigo = :codigoLicenciatario) "
			+ "AND (h.hagPacienLicencCodigo = :codigoLicenciatario) "
			+ "AND (:hagPacienCodigo is  null or h.hagPacienCodigo = :hagPacienCodigo) "
			+ "AND (cast(:fechaDesde as timestamp) is null or h.fecha >= :fechaDesde) "
			+ "AND (cast(:fechaHasta as timestamp) is null or h.fecha < :fechaHasta) "
			+ "ORDER BY h.id.codigo DESC"
			)
	public List<HacCabeceraMensajes> buscarUltimaConversacionFechas(
			@Param("codigoLicenciatario") Integer codigoLicenciatario,
			@Param("fechaDesde") Date fechaDesde,
			@Param("fechaHasta") Date fechaHasta,
			@Param("hagPacienCodigo") Long hagPacienCodigo,
			@Param("estadoAnulado") String estadoAnulado
			);
	
}
