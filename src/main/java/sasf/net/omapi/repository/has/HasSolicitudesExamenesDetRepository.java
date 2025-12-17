package sasf.net.omapi.repository.has;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sasf.net.omapi.model.has.HasSolicitudesExamenesDet;
import sasf.net.omapi.model.has.HasSolicitudesExamenesDetPK;

public interface HasSolicitudesExamenesDetRepository extends JpaRepository<HasSolicitudesExamenesDet,HasSolicitudesExamenesDetPK>{
	@Query("SELECT h From HasSolicitudesExamenesDet h "
			+ "WHERE (h.estado<>:estadoAnulado) "
			+ "AND (h.id.hasSoCabAgeLicencCodigo =:ageLicencCodigo) "
			+ "AND (:codigo is  null or h.id.codigo=:codigo) "
			+ "AND (:hasSoCabCodigo is  null or h.id.hasSoCabCodigo=:hasSoCabCodigo) "
			+ "AND (:hasIdExamen is  null or h.hasIdExamen=:hasIdExamen) "
			+ "AND (:notas is  null or UPPER(h.notas) like %:notas%) "
			+ "AND (:comentarios is  null or UPPER(h.comentarios) like %:comentarios%) "
			+ "ORDER BY h.id.codigo DESC "
			)
	List<HasSolicitudesExamenesDet> buscarPorParametros(
			@Param("ageLicencCodigo")Long ageLicencCodigo,
			@Param("codigo")Long codigo,
			@Param("hasSoCabCodigo")Long hasSoCabCodigo,
			@Param("hasIdExamen")Long hasIdExamen,
			@Param("notas")Object notas,
			@Param("comentarios")Object comentarios,
			@Param("estadoAnulado")String estadoAnulado);

	HasSolicitudesExamenesDet findByIdCodigoAndIdHasSoCabAgeLicencCodigo(Long codigo, Long codigoLicenciatario);

	@Query("SELECT h.hasIdExamen, e.texto, count(codigo) From HasSolicitudesExamenesDet h Join HasListaExamenes e "
			+ "ON h.hasIdExamen=e.id "
			+ "WHERE (h.estado<>:estadoAnulado) "
			+ "AND (h.id.hasSoCabAgeLicencCodigo =:ageLicencCodigo) "
			+ "AND (:hasSoCabCodigo is  null or h.id.hasSoCabCodigo=:hasSoCabCodigo) "
			+ "GROUP BY h.hasIdExamen, e.texto"
			)
	List<ArrayList<Object>> consultarCantidad(
			@Param("ageLicencCodigo")Long ageLicencCodigo,
			@Param("hasSoCabCodigo")Long hasSoCabCodigo,
			@Param("estadoAnulado")String estadoAnulado);

}
