package sasf.net.omapi.repository.has;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sasf.net.omapi.model.has.HasSolicitudesExamenesCab;
import sasf.net.omapi.model.has.HasSolicitudesExamenesCabPK;

public interface HasSolicitudesExamenesCabRepository extends JpaRepository<HasSolicitudesExamenesCab,HasSolicitudesExamenesCabPK>{
	@Query("SELECT h From HasSolicitudesExamenesCab h "
			+ "WHERE (h.estado<>:estadoAnulado) "
			+ "AND (h.id.ageLicencCodigo =:ageLicencCodigo) "
			+ "AND (:codigo is  null or h.id.codigo=:codigo) "
			+ "AND (cast(:fechaDesde as timestamp) is null or h.fechaSolicitud >= :fechaDesde) "
			+ "AND (cast(:fechaHasta as timestamp) is null or h.fechaSolicitud < :fechaHasta) "
			+ "AND (:hagColabCodigo is  null or h.hagColabCodigo=:hagColabCodigo) "
			+ "AND (:hagColabAgeLicencCodigo is  null or h.hagColabAgeLicencCodigo=:hagColabAgeLicencCodigo) "
			+ "AND (:hagPacienCodigo is  null or h.hagPacienCodigo=:hagPacienCodigo) "
			+ "AND (:hagPacienAgeLicencCodigo is  null or h.hagPacienAgeLicencCodigo=:hagPacienAgeLicencCodigo) "
			+ "AND (:estadoSolicitud is  null or h.estadoSolicitud=:estadoSolicitud) "
			+ "ORDER BY h.id.codigo DESC "
			)
	List<HasSolicitudesExamenesCab> buscarPorParametros(
			@Param("ageLicencCodigo")Long ageLicencCodigo,
			@Param("codigo")Long codigo,
			@Param("fechaDesde")Date fechaDesde,
			@Param("fechaHasta")Date fechaHasta,
			@Param("hagColabCodigo")Long hagColabCodigo,
			@Param("hagColabAgeLicencCodigo")Long hagColabAgeLicencCodigo,
			@Param("hagPacienCodigo")Long hagPacienCodigo,
			@Param("hagPacienAgeLicencCodigo")Long hagPacienAgeLicencCodigo,
			@Param("estadoSolicitud")String estadoSolicitud,
			@Param("estadoAnulado")String estadoAnulado);
}
